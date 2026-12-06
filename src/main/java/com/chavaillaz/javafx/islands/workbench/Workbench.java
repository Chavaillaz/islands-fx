package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static javafx.beans.binding.Bindings.bindContent;
import static javafx.collections.FXCollections.observableArrayList;
import static javafx.scene.input.KeyCombination.keyCombination;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.DefaultProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.WritableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ModifiableObservableListBase;
import javafx.collections.ObservableList;
import javafx.css.StyleableProperty;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Skin;
import javafx.scene.control.TableView;
import javafx.scene.control.TreeTableView;
import javafx.scene.control.TreeView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The layout of the main window: the main toolbar along the top, the status bar along the bottom, the stripes of tool
 * window buttons along the sides, and the islands in between: the content in the middle, and the tool windows docked
 * beside it and under it.
 * <p>
 * The workbench is the scene of its window ({@link #createScene(Stage)}), its main toolbar standing in the title bar.
 * Its {@link #getMainMenu() main menu} stands in the menu bar of macOS, and elsewhere in a menu opened by the first
 * button of the main toolbar, unless the application keeps it there on macOS as well
 * ({@link MainMenuPlacement#MAIN_TOOLBAR}). Its {@link #getToolWindows() tool windows} dock as they are added, in
 * their order on each side, and the user moves them from one side to another.
 * <p>
 * The {@link #getActionRegistry() registry of its actions} knows those of its main menu and tool windows, and those
 * the application registers: their shortcuts work wherever the focus stands in the window, and the
 * {@link #getSearchAction() search of the actions} finds them.
 * <p>
 * A tool window the user shows, through its button, menu item or shortcut, takes the focus: on the node that last held
 * it there, or else the first one taking it. Hiding it gives the focus back to the content when the tool window held
 * it, and so does the escape key in the tool window, which stays shown: {@code Shift+Escape} hides it as well.
 * <p>
 * It carries the style class {@code workbench}, the island of the content {@code content-island}, and those of the
 * tool windows {@code tool-window}. The islands carry the pseudo-classes {@code :left-stripe} and
 * {@code :right-stripe} while the stripe on that side shows, the stylesheets spacing them from the edges of the window
 * where no stripe does. An FXML file declares its content as its child, and its tool windows and the menus of its
 * main menu in the elements {@code toolWindows} and {@code mainMenu}.
 */
@DefaultProperty("content")
public final class Workbench extends Control {

    private final boolean systemMenuBar;
    private final MainToolbar mainToolbar = new MainToolbar();
    private final StatusBar statusBar = new StatusBar();
    private final ObjectProperty<@Nullable Node> content = new SimpleObjectProperty<>(this, "content");
    private final Island contentIsland = new Island();
    private final ObservableList<ToolWindow> toolWindows = new ToolWindows();
    private final Map<ToolWindow, Docked> docked = new HashMap<>();
    private final ObservableList<Menu> mainMenu = observableArrayList();
    private final MenuBar systemMenu = new MenuBar();
    private final Button mainMenuButton;
    private final ActionRegistry actionRegistry = new ActionRegistry(this);
    private final NotificationLayer notifications = new NotificationLayer();
    private final ObservableList<SearchProvider> searchProviders = observableArrayList();
    private final ActionSearch search = new ActionSearch(actionRegistry::searchEntries, searchProviders);
    private final Action searchAction = Action.builder("workbench.searchActions", Texts.get("search.action"))
            .icon(Icons.SEARCH)
            .accelerator(keyCombination("Shortcut+Shift+A"))
            .handler(search::open)
            .build();
    /** The node of each island which last held the focus, held weakly so that a node the island dropped goes. */
    private final Map<Node, WeakReference<Node>> lastFocus = new HashMap<>();
    private final EventHandler<KeyEvent> onShortcut = event -> {
        if (actionRegistry.handle(event)) {
            event.consume();
        }
    };

    /**
     * Creates a workbench without content nor tool window yet, its main menu standing in the menu bar of the system
     * on macOS only.
     */
    public Workbench() {
        this(MainMenuPlacement.SYSTEM);
    }

    /**
     * Creates a workbench without content nor tool window yet, its main menu standing where told.
     *
     * @param placement where the main menu stands, such as in the main toolbar on every operating system
     */
    public Workbench(MainMenuPlacement placement) {
        this(requireNonNull(placement, "placement") == MainMenuPlacement.SYSTEM
                && System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("mac"));
    }

    /**
     * Creates a workbench without content nor tool window yet.
     *
     * @param systemMenuBar whether the main menu stands in the menu bar of the system, rather than the main toolbar
     */
    Workbench(boolean systemMenuBar) {
        this.systemMenuBar = systemMenuBar;
        getStyleClass().add("workbench");
        // Takes no focus, as a layout pane: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
        contentIsland.getStyleClass().add("content-island");
        content.subscribe(node -> {
            lastFocus.remove(contentIsland);
            contentIsland.setContent(node);
        });
        ContextMenu toolbarMenu = new ContextMenu();
        mainMenuButton = ActionButtons.createMenuButton(Texts.get("workbench.mainMenu"), Icons.MENU, toolbarMenu,
                MainToolbar.ICON_SIZE);
        if (systemMenuBar) {
            bindContent(systemMenu.getMenus(), mainMenu);
            systemMenu.setUseSystemMenuBar(true);
            // Laid out nowhere: the node only carries the menus to the menu bar of the system
            systemMenu.setManaged(false);
        } else {
            bindContent(toolbarMenu.getItems(), mainMenu);
            mainMenu.addListener((ListChangeListener<Menu>) change -> showMainMenuButton());
        }
        toolWindows.addListener((ListChangeListener<ToolWindow>) change -> {
            List<ToolWindow> removed = new ArrayList<>();
            List<ToolWindow> added = new ArrayList<>();
            while (change.next()) {
                removed.addAll(change.getRemoved());
                added.addAll(change.getAddedSubList());
            }
            // A tool window removed and added again only moved
            removed.stream().filter(toolWindow -> !toolWindows.contains(toolWindow)).forEach(this::undock);
            added.stream().filter(toolWindow -> !docked.containsKey(toolWindow)).forEach(this::dock);
        });
        sceneProperty().subscribe((previous, scene) -> {
            if (previous != null) {
                previous.removeEventHandler(KeyEvent.KEY_PRESSED, onShortcut);
            }
            if (scene != null) {
                scene.addEventHandler(KeyEvent.KEY_PRESSED, onShortcut);
            }
        });
        sceneProperty().flatMap(Scene::focusOwnerProperty).subscribe(this::rememberFocus);
    }

    /**
     * Gives the toolbar along the top of the window.
     *
     * @return the main toolbar
     */
    public MainToolbar getMainToolbar() {
        return mainToolbar;
    }

    /**
     * Gives the bar along the bottom of the window.
     *
     * @return the status bar
     */
    public StatusBar getStatusBar() {
        return statusBar;
    }

    /**
     * Gives what the island in the middle shows, beside the tool windows.
     *
     * @return the property of the content, holding {@code null} for none
     */
    public ObjectProperty<@Nullable Node> contentProperty() {
        return content;
    }

    /**
     * Gives what the island in the middle shows.
     *
     * @return the content, or {@code null} for none
     */
    public @Nullable Node getContent() {
        return content.get();
    }

    /**
     * Shows a content in the island in the middle, beside the tool windows.
     *
     * @param node the content, filling the island, or {@code null} for none
     */
    public void setContent(@Nullable Node node) {
        content.set(node);
    }

    /**
     * Gives the tool windows docked, which dock as they are added and leave the window once removed: their island,
     * button and shortcuts with them, the focus going back to the content when a tool window removed held it. Their
     * order is the one of their buttons and islands on each side.
     *
     * @return the modifiable list of the tool windows, refusing one of the identifier of another one, or docked in
     *         another workbench
     */
    public ObservableList<ToolWindow> getToolWindows() {
        return toolWindows;
    }

    /**
     * Gives the tool window docked under an identifier.
     *
     * @param id the identifier of the tool window
     * @return the tool window, or {@code null} when none of that identifier is docked
     */
    public @Nullable ToolWindow getToolWindow(String id) {
        return toolWindows.stream().filter(each -> each.getId().equals(id)).findFirst().orElse(null);
    }

    /**
     * Gives the menus of the main menu: in the menu bar of the system where it {@link #hasSystemMenuBar() stands
     * there}, otherwise in a menu opened by a button heading the main toolbar while it holds a menu. Their shortcuts
     * work while the menus are closed, and the search of the actions finds their items, under the path of their
     * menus, as they change.
     *
     * @return the modifiable list of the menus, in the order of the menu bar
     */
    public ObservableList<Menu> getMainMenu() {
        return mainMenu;
    }

    /**
     * Gives the registry of the actions of the window, whose shortcuts work wherever the focus stands, such as to
     * register the actions of the toolbars of the application.
     *
     * @return the registry
     */
    public ActionRegistry getActionRegistry() {
        return actionRegistry;
    }

    /**
     * Shows a notification in a balloon over the bottom right corner of the window, under the notifications showing,
     * until it goes away by itself or is closed: once five show, the next ones wait for one of them to go.
     *
     * @param notification the notification
     * @return the subscription, which closes the notification once unsubscribed
     */
    public Subscription showNotification(Notification notification) {
        return notifications.show(notification);
    }

    /**
     * Gives the action opening the search of the actions, whose shortcut is {@code Shortcut+Shift+A}: a field over the
     * window, listing the actions the window knows whose text, menu or description holds the words typed, then what
     * the {@link #getSearchProviders() providers} find, and performing the one chosen. An application can show it in a
     * menu or a toolbar as well.
     *
     * @return the action
     */
    public Action getSearchAction() {
        return searchAction;
    }

    /**
     * Gives the providers finding what the application holds for the search of the actions, such as its records: the
     * search lists what they find after the actions, in their order.
     *
     * @return the modifiable list of the providers
     */
    public ObservableList<SearchProvider> getSearchProviders() {
        return searchProviders;
    }

    /**
     * Tells whether the main menu stands in the menu bar of the system, whose menu of the application then holds the
     * item quitting it, rather than the main toolbar.
     *
     * @return {@code true} on macOS, unless the main menu was placed in the main toolbar
     */
    public boolean hasSystemMenuBar() {
        return systemMenuBar;
    }

    /**
     * Makes the workbench the scene of a stage, its main toolbar standing in the title bar: the stage takes the
     * {@link StageStyle#EXTENDED extended} style, and the buttons of the operating system the height of the main
     * toolbar. The stage is not shown, so that the theme can be applied to the scene before.
     *
     * @param stage the stage, not shown yet, whose style is set
     * @return the scene showing the workbench
     */
    public Scene createScene(Stage stage) {
        Scene scene = new Scene(this);
        stage.initStyle(StageStyle.EXTENDED);
        HeaderBar.setSystemButtonHeight(stage, MainToolbar.HEIGHT);
        stage.setScene(scene);
        return scene;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new WorkbenchSkin(this);
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }

    /**
     * Moves a tool window to a side, among the tool windows docked there, as the user does by dragging its button.
     *
     * @param toolWindow the tool window, docked in this workbench
     * @param anchor     the side
     * @param position   its place among the other tool windows docked on that side, from the first one
     */
    void move(ToolWindow toolWindow, ToolWindowAnchor anchor, int position) {
        boolean moving = toolWindow.getAnchor() != anchor;
        List<ToolWindow> order = new ArrayList<>(toolWindows);
        if (moving && toolWindow.anchorProperty().isBound() || !order.remove(toolWindow)) {
            return;
        }
        List<ToolWindow> side = order.stream().filter(each -> each.getAnchor() == anchor).toList();
        int index;
        if (position < side.size()) {
            index = order.indexOf(side.get(Math.max(0, position)));
        } else {
            index = side.isEmpty() ? order.size() : order.indexOf(side.getLast()) + 1;
        }
        order.add(index, toolWindow);
        if (moving) {
            toolWindow.setAnchor(anchor);
        }
        if (!order.equals(toolWindows)) {
            toolWindows.setAll(order);
        }
    }

    /**
     * Shows a tool window and gives it the focus when hidden, or hides it when shown, as the user asked through its
     * toggle action.
     */
    void toggle(ToolWindow toolWindow) {
        if (toolWindow.isVisible()) {
            hide(toolWindow);
        } else {
            toolWindow.setVisible(true);
            focusInto(getIsland(toolWindow));
        }
    }

    /**
     * Hides a tool window as the user asked, giving the focus back to the content when the tool window held it.
     */
    void hide(ToolWindow toolWindow) {
        boolean focused = holdsFocus(getIsland(toolWindow));
        toolWindow.setVisible(false);
        if (focused) {
            focusInto(contentIsland);
        }
    }

    /**
     * Gives the node holding the focus in the window, for the registry to look up the actions of its parts.
     */
    @Nullable Node getFocusOwner() {
        Scene scene = getScene();
        return scene == null ? null : scene.getFocusOwner();
    }

    /**
     * Gives the island of the content, for the skin to lay it out.
     */
    Island getContentIsland() {
        return contentIsland;
    }

    /**
     * Gives the island of a tool window docked, for the skin to lay it out.
     */
    @Nullable Island getIsland(ToolWindow toolWindow) {
        Docked each = docked.get(toolWindow);
        return each == null ? null : each.island();
    }

    /**
     * Gives the node carrying the main menu to the menu bar of the system, for the skin to put it in the scene.
     */
    MenuBar getSystemMenu() {
        return systemMenu;
    }

    /**
     * Gives the layer of the notifications, for the skin to lay it out over the window.
     */
    NotificationLayer getNotifications() {
        return notifications;
    }

    /**
     * Gives the search of the actions, for the skin to lay it out over the window.
     */
    ActionSearch getSearch() {
        return search;
    }

    /**
     * Heads the main toolbar with the button of the main menu while it holds a menu, out of the items of the
     * application.
     */
    private void showMainMenuButton() {
        mainToolbar.menuButtonProperty().set(mainMenu.isEmpty() ? null : mainMenuButton);
    }

    /**
     * Docks the island of a tool window, headed by its title and the buttons of its actions, which follow the tool
     * window as the application changes them, as its content does: a content created on first show is created once
     * the island shows in a scene. A tool window showing beside others on its side takes their width, or their height
     * at the bottom, so that the side keeps its size.
     */
    private void dock(ToolWindow toolWindow) {
        toolWindow.setWorkbench(this);
        Label title = new Label();
        title.getStyleClass().add("tool-window-title");
        title.textProperty().bind(toolWindow.titleProperty());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox();
        header.getStyleClass().add("tool-window-header");
        Runnable showActions = () -> {
            header.getChildren().setAll(title, spacer);
            toolWindow.getActions().forEach(action -> header.getChildren().add(ActionButtons.create(action)));
            header.getChildren().add(ActionButtons.create(toolWindow.getHideAction()));
        };
        showActions.run();
        ListChangeListener<Action> followActions = change -> showActions.run();
        toolWindow.getActions().addListener(followActions);

        BorderPane toolWindowLayout = new BorderPane();
        toolWindowLayout.setTop(header);
        Subscription showingContent = toolWindow.contentProperty().subscribe(toolWindowLayout::setCenter)
                .and(() -> toolWindowLayout.setCenter(null));
        Island island = new Island(toolWindowLayout);
        island.getStyleClass().add("tool-window");
        // Lists, tables and trees consume the escape key even while editing nothing: the island takes it first
        island.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (inViewEditingNothing(event.getTarget())) {
                escape(toolWindow, event);
            }
        });
        island.addEventHandler(KeyEvent.KEY_PRESSED, event -> escape(toolWindow, event));
        Subscription sizing = toolWindow.visibleProperty().subscribe((wasShown, shown) -> {
            if (shown) {
                matchSide(toolWindow);
            }
        }).and(toolWindow.anchorProperty().subscribe((previous, anchor) -> matchSide(toolWindow)));
        Subscription creatingContent = island.sceneProperty().subscribe(scene -> createContent(toolWindow, island))
                .and(toolWindow.visibleProperty().subscribe(shown -> createContent(toolWindow, island)));
        Subscription following = sizing.and(showingContent).and(creatingContent)
                .and(() -> toolWindow.getActions().removeListener(followActions));
        docked.put(toolWindow, new Docked(island, following));
    }

    /**
     * Creates the content of a tool window waiting for its first show, once it shows in a scene.
     */
    private static void createContent(ToolWindow toolWindow, Island island) {
        if (toolWindow.isVisible() && island.getScene() != null) {
            toolWindow.createContent();
        }
    }

    /**
     * Undocks a tool window, the focus going back to the content when the tool window held it.
     */
    private void undock(ToolWindow toolWindow) {
        Docked each = docked.remove(toolWindow);
        if (each == null) {
            return;
        }
        if (holdsFocus(each.island())) {
            focusInto(contentIsland);
        }
        lastFocus.remove(each.island());
        each.following().unsubscribe();
        each.island().setContent(null);
        toolWindow.setWorkbench(null);
    }

    /**
     * Gives a tool window showing the size of the others showing on its side: their width, or their height at the
     * bottom, unless the application binds it.
     */
    private void matchSide(ToolWindow toolWindow) {
        if (!toolWindow.isVisible()) {
            return;
        }
        boolean bottom = toolWindow.getAnchor() == ToolWindowAnchor.BOTTOM;
        DoubleProperty size = bottom ? toolWindow.heightProperty() : toolWindow.widthProperty();
        if (size.isBound()) {
            return;
        }
        toolWindows.stream()
                .filter(other -> other != toolWindow && other.isVisible())
                .filter(other -> other.getAnchor() == toolWindow.getAnchor())
                .findFirst()
                .ifPresent(other -> size.set(bottom ? other.getHeight() : other.getWidth()));
    }

    /**
     * Remembers the node of an island holding the focus, the content or a tool window, to give it back the focus.
     */
    private void rememberFocus(@Nullable Node owner) {
        for (Node node = owner; node != null; node = node.getParent()) {
            if (node == contentIsland || node instanceof Island island && docked.values().stream()
                    .anyMatch(each -> each.island() == island)) {
                lastFocus.put(node, new WeakReference<>(owner));
                return;
            }
        }
    }

    private boolean holdsFocus(@Nullable Node island) {
        return island != null && within(getFocusOwner(), island);
    }

    /**
     * Gives the focus to an island: to the node it last held, or else to the first one of the island taking the focus.
     */
    private void focusInto(@Nullable Node island) {
        if (island == null) {
            return;
        }
        WeakReference<Node> remembered = lastFocus.get(island);
        Node last = remembered == null ? null : remembered.get();
        Node target = last != null && within(last, island) && showing(last, island) && !last.isDisabled()
                ? last
                : firstFocusable(island);
        if (target != null) {
            target.requestFocus();
        }
    }

    /**
     * Gives the focus back to the content on the escape key left to the tool window, hiding it as well with the shift
     * key down unless the application binds its visibility.
     */
    private void escape(ToolWindow toolWindow, KeyEvent event) {
        if (event.getCode() != KeyCode.ESCAPE || event.isControlDown() || event.isAltDown() || event.isMetaDown()) {
            return;
        }
        if (event.isShiftDown() && !toolWindow.visibleProperty().isBound()) {
            hide(toolWindow);
        } else {
            focusInto(contentIsland);
        }
        event.consume();
    }

    /**
     * Tells whether a target of the keyboard stands in a list, a table or a tree editing none of its cells.
     */
    private static boolean inViewEditingNothing(@Nullable Object target) {
        for (Node node = target instanceof Node start ? start : null; node != null; node = node.getParent()) {
            switch (node) {
                case ListView<?> list -> {
                    return list.getEditingIndex() < 0;
                }
                case TableView<?> table -> {
                    return table.getEditingCell() == null;
                }
                case TreeView<?> tree -> {
                    return tree.getEditingItem() == null;
                }
                case TreeTableView<?> tree -> {
                    return tree.getEditingCell() == null;
                }
                default -> {
                    // Not a view, its parent may be one
                }
            }
        }
        return false;
    }

    private static boolean within(@Nullable Node node, Node ancestor) {
        for (Node each = node; each != null; each = each.getParent()) {
            if (each == ancestor) {
                return true;
            }
        }
        return false;
    }

    private static boolean showing(Node node, Node ancestor) {
        for (Node each = node; each != null && each != ancestor; each = each.getParent()) {
            if (!each.isVisible()) {
                return false;
            }
        }
        return true;
    }

    private static @Nullable Node firstFocusable(Node node) {
        if (!node.isVisible() || node.isDisabled()) {
            return null;
        }
        if (node.isFocusTraversable()) {
            return node;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                Node found = firstFocusable(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /**
     * The island of a tool window docked, and what follows the tool window for it.
     */
    private record Docked(Island island, Subscription following) {
    }

    /**
     * The tool windows docked, refusing one of the identifier of another one, or docked in another workbench.
     */
    private final class ToolWindows extends ModifiableObservableListBase<ToolWindow> {

        private final List<ToolWindow> list = new ArrayList<>();

        @Override
        public ToolWindow get(int index) {
            return list.get(index);
        }

        @Override
        public int size() {
            return list.size();
        }

        @Override
        protected void doAdd(int index, ToolWindow toolWindow) {
            check(toolWindow, null);
            list.add(index, toolWindow);
        }

        @Override
        protected ToolWindow doSet(int index, ToolWindow toolWindow) {
            check(toolWindow, list.get(index));
            return list.set(index, toolWindow);
        }

        @Override
        protected ToolWindow doRemove(int index) {
            return list.remove(index);
        }

        /**
         * Sorts the tool windows at once: set one by one, as a list sorts by default, one would stand twice meanwhile.
         */
        @Override
        public void sort(@Nullable Comparator<? super ToolWindow> comparator) {
            List<ToolWindow> sorted = new ArrayList<>(list);
            sorted.sort(comparator);
            if (!sorted.equals(list)) {
                setAll(sorted);
            }
        }

        private void check(ToolWindow toolWindow, @Nullable ToolWindow replaced) {
            requireNonNull(toolWindow, "toolWindow");
            if (toolWindow.getWorkbench() != null && toolWindow.getWorkbench() != Workbench.this) {
                throw new IllegalArgumentException("The tool window " + toolWindow.getId()
                        + " docks in another workbench");
            }
            for (ToolWindow other : list) {
                if (other != replaced && other.getId().equals(toolWindow.getId())) {
                    throw new IllegalArgumentException("A tool window named " + toolWindow.getId()
                            + " is already docked");
                }
            }
        }
    }
}
