package com.chavaillaz.javafx.islands.action;

import java.util.List;
import java.util.Map;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.WeakListChangeListener;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.icon.IconView;

/**
 * Shows actions as menu items: the menus of a main menu, or the items of a context menu.
 * <p>
 * An item follows its action: it shows its text, icon and shortcut, is disabled along with it, and a toggle action is
 * shown as a check menu item reflecting whether the action is selected. The action an item shows is found back with
 * {@link #getAction(MenuItem)}. A menu showing a group follows its text and elements as they change.
 * <p>
 * The items and menus an FXML file declares show an action or a group through the static properties
 * {@code ActionMenus.action} and {@code ActionMenus.group}, such as {@code <Menu ActionMenus.group="$file"/>}.
 */
public final class ActionMenus {

    /** The key keeping, in the properties of a menu, the listener following the elements of its group. */
    private static final String ELEMENTS_KEY = ActionMenus.class.getName() + ".elements";

    private ActionMenus() {
    }

    /**
     * Creates a menu for each group, such as the menus of the main menu of a workbench, each following its group.
     *
     * @param groups the groups, in the order of their menus
     * @return the menus
     */
    public static List<Menu> createMenus(List<ActionGroup> groups) {
        return groups.stream()
                .map(ActionMenus::createMenu)
                .toList();
    }

    /**
     * Creates a menu holding the elements of a group, which follows the text and elements of the group as they change.
     *
     * @param group the group
     * @return the menu
     */
    public static Menu createMenu(ActionGroup group) {
        Menu menu = new Menu();
        setGroup(menu, group);
        return menu;
    }

    /**
     * Makes a menu the application created show a group, as a menu {@link #createMenu(ActionGroup) created} for it
     * does, such as a menu an FXML file declares: its items become those of the elements of the group.
     *
     * @param menu  the menu
     * @param group the group
     */
    public static void setGroup(Menu menu, ActionGroup group) {
        menu.getProperties().put(ActionGroup.class, group);
        menu.setMnemonicParsing(false);
        menu.textProperty().bind(group.textProperty());
        follow(menu.getItems(), menu.getProperties(), group);
    }

    /**
     * Gives the group a menu shows.
     *
     * @param menu the menu
     * @return the group, or {@code null} for a menu showing none
     */
    public static @Nullable ActionGroup getGroup(Menu menu) {
        return menu.getProperties().get(ActionGroup.class) instanceof ActionGroup group ? group : null;
    }

    /**
     * Creates a context menu holding the elements of a group, which follows the elements as they change, such as the
     * menu of a table.
     *
     * @param group the group
     * @return the context menu
     */
    public static ContextMenu createContextMenu(ActionGroup group) {
        ContextMenu menu = new ContextMenu();
        follow(menu.getItems(), menu.getProperties(), group);
        return menu;
    }

    /**
     * Creates the items showing elements as they stand, a group being shown as a submenu following it.
     *
     * @param elements the elements, in the order of their items
     * @return the items
     */
    public static List<MenuItem> createItems(List<? extends ActionElement> elements) {
        return elements.stream()
                .map(ActionMenus::createItem)
                .toList();
    }

    /**
     * Creates the item showing an element.
     *
     * @param element the element
     * @return a menu for a group, a separator for a separator, and an item performing the action for an action
     */
    public static MenuItem createItem(ActionElement element) {
        return switch (element) {
            case Action action -> {
                MenuItem item = action.isToggle() ? new CheckMenuItem() : new MenuItem();
                show(item, action);
                yield item;
            }
            case ActionGroup group -> createMenu(group);
            case ActionSeparator _ -> new SeparatorMenuItem();
        };
    }

    /**
     * Makes an item the application created show an action, as an item {@link #createItem(ActionElement) created}
     * for it does, such as an item an FXML file declares.
     *
     * @param item   the item, a check menu item for a toggle action and another item otherwise
     * @param action the action
     * @throws IllegalArgumentException when the item and the action do not match
     */
    public static void setAction(MenuItem item, Action action) {
        if (action.isToggle() != item instanceof CheckMenuItem || item instanceof Menu) {
            throw new IllegalArgumentException("The action " + action.getId()
                    + (action.isToggle() ? " toggles a state, shown by a check menu item" : " shows in a menu item"));
        }
        show(item, action);
    }

    /**
     * Gives the action an item shows, as the workbench finds the actions of its main menu.
     *
     * @param item the item
     * @return the action, or {@code null} for an item this class did not create, or one that left the menu of a group
     */
    public static @Nullable Action getAction(MenuItem item) {
        return item.getProperties().get(Action.class) instanceof Action action ? action : null;
    }

    /**
     * Fills the items of a menu with those showing the elements of a group, then changes them as the elements change,
     * through a listener kept in the properties of the menu: the group, which can outlive its menus, holds none of
     * them. The menu stops following the group it showed before.
     */
    private static void follow(ObservableList<MenuItem> items, Map<Object, Object> properties, ActionGroup group) {
        unfollow(properties);
        items.forEach(ActionMenus::release);
        items.setAll(createItems(group.getElements()));
        // The elements of a group are replaced rather than permuted, even when sorted
        ListChangeListener<ActionElement> listener = change -> {
            while (change.next()) {
                int from = change.getFrom();
                List<MenuItem> removed = items.subList(from, from + change.getRemovedSize());
                removed.forEach(ActionMenus::release);
                removed.clear();
                items.addAll(from, createItems(change.getAddedSubList()));
            }
        };
        WeakListChangeListener<ActionElement> weakListener = new WeakListChangeListener<>(listener);
        properties.put(ELEMENTS_KEY, new Following(group, listener, weakListener));
        group.getElements().addListener(weakListener);
    }

    /**
     * Stops a menu following the group it showed, if any.
     */
    private static void unfollow(Map<Object, Object> properties) {
        if (properties.remove(ELEMENTS_KEY) instanceof Following former) {
            former.group().getElements().removeListener(former.weakListener());
        }
    }

    /**
     * Lets an item leaving its menu go of the action or the group it showed: a hidden menu keeps the nodes of the
     * items removed, and so the items, until it shows again.
     */
    private static void release(MenuItem item) {
        if (item.getProperties().remove(Action.class) != null) {
            Action.unfollowSelected(item.getProperties());
            item.setOnAction(null);
            item.textProperty().unbind();
            item.acceleratorProperty().unbind();
            item.disableProperty().unbind();
        }
        if (item instanceof Menu menu && menu.getProperties().remove(ActionGroup.class) != null) {
            unfollow(menu.getProperties());
            menu.textProperty().unbind();
            menu.getItems().forEach(ActionMenus::release);
        }
    }

    private static void show(MenuItem item, Action action) {
        item.getProperties().put(Action.class, action);
        if (item instanceof CheckMenuItem checkItem) {
            action.followSelected(checkItem.getProperties(), checkItem::setSelected);
            // The item checks itself when chosen: it is set back to what the action toggled once performed
            checkItem.setOnAction(event -> {
                action.perform();
                checkItem.setSelected(action.isSelected());
            });
        } else {
            item.setOnAction(event -> action.perform());
        }
        item.textProperty().bind(action.textProperty());
        item.setMnemonicParsing(false);
        item.acceleratorProperty().bind(action.acceleratorProperty());
        item.disableProperty().bind(action.disabledProperty());
        item.setGraphic(action.getIcon() == null ? null : new IconView(action.getIcon()));
    }

    /**
     * The group a menu follows, through the listener the menu holds and the weak one the group holds.
     */
    private record Following(ActionGroup group, ListChangeListener<ActionElement> listener,
                             WeakListChangeListener<ActionElement> weakListener) {
    }
}
