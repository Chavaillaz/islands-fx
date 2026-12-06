package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;
import static javafx.beans.binding.Bindings.createStringBinding;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ModifiableObservableListBase;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.scene.Node;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionMenus;

/**
 * The actions a window knows, by their identifier, whose shortcuts work wherever the focus stands and which the search
 * of the actions finds: those of its main menu, those the application {@link #getActions() registers}, and those of
 * its tool windows. A part of the window, such as an editor, has {@link #getContextActions(Node) actions of its own},
 * known while the focus stands in it, so that the same identifier and shortcut can stand for an action of each part.
 * <p>
 * A shortcut performs the first action of it found, enabled or not: in the parts of the window holding the focus, from
 * the innermost, then in the main menu, then among the actions registered, then in the tool windows, in their order.
 * Where the main menu stands in the menu bar of the system, its shortcuts are left to it. The shortcuts are looked up
 * as they are pressed, so that an action whose shortcut the user changes works under its new one at once.
 */
public final class ActionRegistry {

    /** The key keeping, in the properties of a node, the actions of the part of the window it stands for. */
    private static final String CONTEXT_KEY = ActionRegistry.class.getName() + ".context";

    /** The key keeping, in the properties of a menu item the application made, the action standing for it. */
    private static final String MENU_ACTION_KEY = ActionRegistry.class.getName() + ".menuAction";

    private final Workbench workbench;
    private final ObservableList<Action> actions = new Registered();

    ActionRegistry(Workbench workbench) {
        this.workbench = workbench;
    }

    /**
     * Gives the actions the application registers, those the window does not show by itself, such as the actions of
     * the toolbars and headers of the application, or of a view it opens and closes.
     *
     * @return the modifiable list of the actions, each of an identifier no other action of the window has
     */
    public ObservableList<Action> getActions() {
        return actions;
    }

    /**
     * Gives the actions of a part of the window, such as an editor, which the window knows while the focus stands in
     * it: their shortcuts come before those of the window there, and the search of the actions finds them.
     *
     * @param node the node of the part of the window, such as the content of a tab
     * @return the modifiable list of the actions of the part, kept in the properties of the node
     */
    @SuppressWarnings("unchecked")
    public static ObservableList<Action> getContextActions(Node node) {
        return (ObservableList<Action>) node.getProperties()
                .computeIfAbsent(CONTEXT_KEY, key -> FXCollections.<Action>observableArrayList());
    }

    /**
     * Gives an action of the window by its identifier: in the parts of the window holding the focus first, from the
     * innermost, then among the actions it knows everywhere.
     *
     * @param id the identifier of the action
     * @return the action, or {@code null} when the window knows none of that identifier
     */
    public @Nullable Action getAction(String id) {
        requireNonNull(id, "id");
        for (Node node = workbench.getFocusOwner(); node != null; node = node.getParent()) {
            for (Action action : contextActions(node)) {
                if (action.getId().equals(id)) {
                    return action;
                }
            }
        }
        return getKnownActions().stream().filter(action -> action.getId().equals(id)).findFirst().orElse(null);
    }

    /**
     * Gives the actions the window knows wherever the focus stands, each once: those of its main menu, those
     * registered, those of its tool windows, then the one opening the search of the actions.
     *
     * @return the actions, in the order their shortcuts are looked up
     */
    public List<Action> getKnownActions() {
        Map<Action, Boolean> known = new LinkedHashMap<>();
        menuItems(workbench.getMainMenu(), "", (item, path) -> known.putIfAbsent(action(item, path), Boolean.TRUE));
        everywhere().forEach(action -> known.putIfAbsent(action, Boolean.TRUE));
        return List.copyOf(known.keySet());
    }

    /**
     * Performs the action a key pressed stands for, or chooses the item of the main menu of that shortcut.
     *
     * @param event the key pressed
     * @return {@code true} when the key stood for an action
     */
    boolean handle(KeyEvent event) {
        if (workbench.hasSystemMenuBar() && menuItemOf(event) != null) {
            return false;
        }
        for (Node node = workbench.getFocusOwner(); node != null; node = node.getParent()) {
            for (Action action : contextActions(node)) {
                if (matches(action.getAccelerator(), event)) {
                    action.perform();
                    return true;
                }
            }
        }
        MenuItem item = workbench.hasSystemMenuBar() ? null : menuItemOf(event);
        if (item != null) {
            choose(item);
            return true;
        }
        for (Action action : everywhere()) {
            if (matches(action.getAccelerator(), event)) {
                action.perform();
                return true;
            }
        }
        return false;
    }

    /**
     * Gives the entries of the search of the actions: those of the main menu under the path of their menus, then those
     * of the parts of the window holding the focus, then the others, the action opening the search left out.
     *
     * @param focus the node holding the focus before the search opened, if any
     * @return the entries, each action once
     */
    List<ActionSearch.Entry> searchEntries(@Nullable Node focus) {
        Map<Action, ActionSearch.Entry> entries = new LinkedHashMap<>();
        menuItems(workbench.getMainMenu(), "", (item, path) -> {
            Action action = action(item, path);
            entries.putIfAbsent(action, new ActionSearch.Entry(action, path));
        });
        for (Node node = focus; node != null; node = node.getParent()) {
            contextActions(node).forEach(action -> entries.putIfAbsent(action, new ActionSearch.Entry(action, "")));
        }
        everywhere().forEach(action -> entries.putIfAbsent(action, new ActionSearch.Entry(action, "")));
        entries.remove(workbench.getSearchAction());
        return List.copyOf(entries.values());
    }

    /**
     * Gives the path of the menus holding each action of the main menu, as {@code View › Theme}.
     *
     * @return the paths, by action
     */
    Map<Action, String> menuPaths() {
        Map<Action, String> paths = new HashMap<>();
        menuItems(workbench.getMainMenu(), "", (item, path) -> paths.putIfAbsent(action(item, path), path));
        return paths;
    }

    /**
     * Gives the actions known everywhere out of the main menu: those registered, those of the tool windows, then the
     * one opening the search of the actions.
     */
    private List<Action> everywhere() {
        List<Action> known = new ArrayList<>(actions);
        for (ToolWindow toolWindow : workbench.getToolWindows()) {
            known.add(toolWindow.getToggleAction());
            known.addAll(toolWindow.getActions());
        }
        known.add(workbench.getSearchAction());
        return known;
    }

    private @Nullable MenuItem menuItemOf(KeyEvent event) {
        List<MenuItem> found = new ArrayList<>(1);
        menuItems(workbench.getMainMenu(), "", (item, path) -> {
            if (found.isEmpty() && matches(item.getAccelerator(), event)) {
                found.add(item);
            }
        });
        return found.isEmpty() ? null : found.getFirst();
    }

    @SuppressWarnings("unchecked")
    private static List<Action> contextActions(Node node) {
        return node.getProperties().get(CONTEXT_KEY) instanceof List<?> list ? (List<Action>) list : List.of();
    }

    private static boolean matches(@Nullable KeyCombination accelerator, KeyEvent event) {
        return accelerator != null && accelerator.match(event);
    }

    /**
     * Walks the items of menus that the user chooses, those of their submenus included, each with the path of its
     * menus, as {@code View › Theme}.
     */
    private static void menuItems(List<? extends MenuItem> items, String path, MenuItemVisitor visitor) {
        for (MenuItem item : items) {
            String text = shownText(item);
            if (item instanceof Menu menu) {
                menuItems(menu.getItems(), path.isEmpty() ? text : path + " › " + text, visitor);
            } else if (!(item instanceof SeparatorMenuItem) && !text.isEmpty()) {
                visitor.visit(item, path);
            }
        }
    }

    /**
     * Gives the action an item of a menu shows, or the one standing for an item the application made itself, which
     * chooses it as a click does and shares its shortcut.
     */
    private static Action action(MenuItem item, String path) {
        Action shown = ActionMenus.getAction(item);
        if (shown != null) {
            return shown;
        }
        return (Action) item.getProperties().computeIfAbsent(MENU_ACTION_KEY, key -> wrap(item, path));
    }

    private static Action wrap(MenuItem item, String path) {
        String text = shownText(item);
        Action.Builder builder = Action.builder("menu." + path + '.' + text, text)
                .text(createStringBinding(() -> shownText(item), item.textProperty(), item.mnemonicParsingProperty()))
                .disabled(item.disableProperty())
                .handler(() -> choose(item));
        if (item.getAccelerator() != null) {
            builder.accelerator(item.getAccelerator());
        }
        if (item instanceof CheckMenuItem check) {
            builder.selected(check.selectedProperty());
        } else if (item instanceof RadioMenuItem radio) {
            builder.selected(radio.selectedProperty());
        }
        Action action = builder.build();
        // The item and the action keep the same shortcut, whichever of them is given another one
        action.acceleratorProperty().bindBidirectional(item.acceleratorProperty());
        return action;
    }

    /**
     * Gives the text a menu item shows, without the underscore marking its mnemonic while it parses one.
     */
    private static String shownText(MenuItem item) {
        String text = requireNonNullElse(item.getText(), "");
        return item.isMnemonicParsing() ? withoutMnemonic(text) : text;
    }

    /**
     * Takes the first mnemonic out of a text, as JavaFX does: {@code _x} leaves {@code x}, {@code _(x)} leaves
     * nothing, and an underscore doubled before it leaves one.
     */
    static String withoutMnemonic(String text) {
        StringBuilder shown = new StringBuilder(text.length());
        for (int index = 0; index < text.length(); index++) {
            char each = text.charAt(index);
            char next = index + 1 < text.length() ? text.charAt(index + 1) : ' ';
            if (each == '_' && next == '_') {
                shown.append(each);
                index++;
            } else if (each == '_' && next == '(' && index + 3 < text.length()
                    && !Character.isWhitespace(text.charAt(index + 2)) && text.charAt(index + 3) == ')') {
                return shown.append(text, index + 4, text.length()).toString();
            } else if (each == '_' && !Character.isWhitespace(next)) {
                return shown.append(text, index + 1, text.length()).toString();
            } else {
                shown.append(each);
            }
        }
        return shown.toString();
    }

    /**
     * Chooses an item of a menu as its shortcut does in a menu bar: the item and its menu validate it first, then,
     * unless disabled, a check item is toggled, a radio item selected, or toggled when in no group, and the item fired.
     */
    static void choose(MenuItem item) {
        validate(item);
        if (item.getParentMenu() != null) {
            validate(item.getParentMenu());
        }
        if (item.isDisable()) {
            return;
        }
        switch (item) {
            case CheckMenuItem check -> check.setSelected(!check.isSelected());
            case RadioMenuItem radio -> radio.setSelected(radio.getToggleGroup() != null || !radio.isSelected());
            default -> {
                // Only fired
            }
        }
        item.fire();
    }

    /**
     * Asks an item of a menu, or a menu, to update its state before it is chosen, as a menu showing does.
     */
    private static void validate(MenuItem item) {
        if (item.getOnMenuValidation() != null) {
            Event.fireEvent(item, new Event(MenuItem.MENU_VALIDATION_EVENT));
        }
    }

    /**
     * Visits an item of a menu, under the path of its menus.
     */
    @FunctionalInterface
    private interface MenuItemVisitor {

        void visit(MenuItem item, String path);
    }

    /**
     * The actions the application registers, refusing one registered already, or of the identifier of another action
     * the window knows.
     */
    private final class Registered extends ModifiableObservableListBase<Action> {

        private final List<Action> list = new ArrayList<>();

        @Override
        public Action get(int index) {
            return list.get(index);
        }

        @Override
        public int size() {
            return list.size();
        }

        @Override
        protected void doAdd(int index, Action action) {
            check(action, null);
            list.add(index, action);
        }

        @Override
        protected Action doSet(int index, Action action) {
            check(action, list.get(index));
            return list.set(index, action);
        }

        @Override
        protected Action doRemove(int index) {
            return list.remove(index);
        }

        /**
         * Sorts the actions at once: set one by one, as a list sorts by default, one would stand twice meanwhile.
         */
        @Override
        public void sort(@Nullable Comparator<? super Action> comparator) {
            List<Action> sorted = new ArrayList<>(list);
            sorted.sort(comparator);
            if (!sorted.equals(list)) {
                setAll(sorted);
            }
        }

        private void check(Action action, @Nullable Action replaced) {
            requireNonNull(action, "action");
            if (action != replaced && list.contains(action)) {
                throw new IllegalArgumentException("The action " + action.getId() + " is registered already");
            }
            for (Action known : getKnownActions()) {
                if (known != action && known != replaced && known.getId().equals(action.getId())) {
                    throw new IllegalArgumentException("Another action of the identifier " + action.getId()
                            + " is known in the window");
                }
            }
        }
    }
}
