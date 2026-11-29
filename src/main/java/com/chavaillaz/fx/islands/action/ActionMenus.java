package com.chavaillaz.fx.islands.action;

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

import com.chavaillaz.fx.islands.icon.IconView;

/**
 * Shows actions as menu items: the menus of a main menu, or the items of a context menu.
 * <p>
 * An item follows its action: it shows its text, icon and shortcut, is disabled along with it, and a toggle action is
 * shown as a check menu item reflecting whether the action is selected. The action an item shows is found back with
 * {@link #getAction(MenuItem)}. A menu showing a group follows its text and elements as they change.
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
        menu.setMnemonicParsing(false);
        menu.textProperty().bind(group.textProperty());
        follow(menu.getItems(), menu.getProperties(), group);
        return menu;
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
            case Action action -> createActionItem(action);
            case ActionGroup group -> createMenu(group);
            case ActionSeparator _ -> new SeparatorMenuItem();
        };
    }

    /**
     * Gives the action an item shows, as the workbench finds the actions of its main menu.
     *
     * @param item the item
     * @return the action, or {@code null} for an item this class did not create
     */
    public static @Nullable Action getAction(MenuItem item) {
        return item.getProperties().get(Action.class) instanceof Action action ? action : null;
    }

    /**
     * Fills the items of a menu with those showing the elements of a group, then changes them as the elements change,
     * through a listener kept in the properties of the menu: the group, which can outlive its menus, holds none of
     * them.
     */
    private static void follow(ObservableList<MenuItem> items, Map<Object, Object> properties, ActionGroup group) {
        items.setAll(createItems(group.getElements()));
        // The elements of a group are replaced rather than permuted, even when sorted
        ListChangeListener<ActionElement> listener = change -> {
            while (change.next()) {
                int from = change.getFrom();
                items.subList(from, from + change.getRemovedSize()).clear();
                items.addAll(from, createItems(change.getAddedSubList()));
            }
        };
        properties.put(ELEMENTS_KEY, listener);
        group.getElements().addListener(new WeakListChangeListener<>(listener));
    }

    private static MenuItem createActionItem(Action action) {
        MenuItem item;
        if (action.isToggle()) {
            CheckMenuItem checkItem = new CheckMenuItem(action.getText());
            action.followSelected(checkItem.getProperties(), checkItem::setSelected);
            // The item checks itself when chosen: it is set back to what the action toggled once performed
            checkItem.setOnAction(event -> {
                action.perform();
                checkItem.setSelected(action.isSelected());
            });
            item = checkItem;
        } else {
            item = new MenuItem(action.getText());
            item.setOnAction(event -> action.perform());
        }
        item.getProperties().put(Action.class, action);
        item.textProperty().bind(action.textProperty());
        item.setMnemonicParsing(false);
        item.acceleratorProperty().bind(action.acceleratorProperty());
        item.disableProperty().bind(action.disabledProperty());
        if (action.getIcon() != null) {
            item.setGraphic(new IconView(action.getIcon()));
        }
        return item;
    }
}
