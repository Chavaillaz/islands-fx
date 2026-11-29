package com.chavaillaz.fx.islands.workbench;

import java.util.ArrayList;
import java.util.List;

import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.skin.TabPaneSkin;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import org.jspecify.annotations.Nullable;

import com.chavaillaz.fx.islands.action.ActionButtons;
import com.chavaillaz.fx.islands.internal.Texts;

/**
 * The skin of {@link ContentTabs}: the one of a tab pane, the area of its tab headers narrowed to leave the room of the
 * bar of its actions at its end. A tab without a menu of its own gets the one closing tabs, which pins an editor tab
 * as well, and the pin standing for the close button of a pinned tab unpins it.
 */
final class ContentTabsSkin extends TabPaneSkin {

    /** The gap between the buttons of the actions, and between the last tab and the first button, in pixels. */
    static final double SPACING = 2;

    private final HBox actionBar = new HBox(SPACING);
    private final ContextMenu menu = new ContextMenu();
    private final EventHandler<ContextMenuEvent> onMenuRequested = this::showMenu;
    private final EventHandler<MouseEvent> onPinPressed = this::unpinOnPress;

    ContentTabsSkin(ContentTabs tabs) {
        super(tabs);
        actionBar.getStyleClass().add("content-tabs-actions");
        actionBar.setAlignment(Pos.CENTER_RIGHT);
        showActions();
        registerListChangeListener(tabs.getActions(), change -> showActions());
    }

    @Override
    public void install() {
        super.install();
        getChildren().add(actionBar);
        getSkinnable().addEventHandler(ContextMenuEvent.CONTEXT_MENU_REQUESTED, onMenuRequested);
        getSkinnable().addEventFilter(MouseEvent.MOUSE_PRESSED, onPinPressed);
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        menu.hide();
        getSkinnable().removeEventHandler(ContextMenuEvent.CONTEXT_MENU_REQUESTED, onMenuRequested);
        getSkinnable().removeEventFilter(MouseEvent.MOUSE_PRESSED, onPinPressed);
        getChildren().remove(actionBar);
        super.dispose();
    }

    @Override
    protected void layoutChildren(double x, double y, double w, double h) {
        super.layoutChildren(x, y, w, h);
        Region header = headerArea();
        boolean shown = header != null && !actionBar.getChildren().isEmpty();
        actionBar.setVisible(shown);
        if (shown) {
            double width = snapSizeX(actionBar.prefWidth(-1));
            double height = snapSizeY(actionBar.prefHeight(width));
            double right = header.getLayoutX() + header.getWidth() - header.snappedRightInset();
            header.resize(Math.max(0, header.getWidth() - width - SPACING), header.getHeight());
            actionBar.resizeRelocate(right - width, header.getLayoutY() + (header.getHeight() - height) / 2,
                    width, height);
        }
    }

    /**
     * Gives the menu of the tabs, for the tests to look into.
     */
    ContextMenu getMenu() {
        return menu;
    }

    /**
     * Fills the menu for a tab: closing it, the others, those on its right or all of them, then pinning an editor tab.
     */
    void fillMenu(Tab tab) {
        ContentTabs tabs = (ContentTabs) getSkinnable();
        List<Tab> all = tabs.getTabs();
        List<Tab> right = all.subList(all.indexOf(tab) + 1, all.size());
        MenuItem close = item("close", () -> tabs.close(tab), !tabs.canClose(tab));
        MenuItem closeOthers = item("tabs.closeOthers", () -> tabs.closeOthers(tab),
                all.stream().noneMatch(other -> other != tab && closableUnpinned(tabs, other)));
        MenuItem closeRight = item("tabs.closeRight", () -> tabs.closeToTheRight(tab),
                right.stream().noneMatch(other -> closableUnpinned(tabs, other)));
        MenuItem closeAll = item("tabs.closeAll", tabs::closeAll,
                all.stream().noneMatch(other -> closableUnpinned(tabs, other)));
        List<MenuItem> items = new ArrayList<>(List.of(close, closeOthers, closeRight, closeAll));
        if (tab instanceof EditorTab editor) {
            boolean pinned = editor.isPinned();
            items.add(new SeparatorMenuItem());
            items.add(item(pinned ? "tabs.unpin" : "tabs.pin", () -> editor.setPinned(!pinned), false));
        }
        menu.getItems().setAll(items);
    }

    private static boolean closableUnpinned(ContentTabs tabs, Tab tab) {
        return tabs.canClose(tab) && !ContentTabs.isPinned(tab);
    }

    private static MenuItem item(String key, Runnable action, boolean disabled) {
        MenuItem item = new MenuItem(Texts.get(key));
        item.setMnemonicParsing(false);
        item.setDisable(disabled);
        item.setOnAction(event -> action.run());
        return item;
    }

    /**
     * Shows the menu of the tab the request comes from, unless the tab has a menu of its own, which its header shows.
     */
    private void showMenu(ContextMenuEvent event) {
        Tab tab = tabAt(event.getTarget());
        if (tab != null && tab.getContextMenu() == null) {
            fillMenu(tab);
            menu.show(getSkinnable(), event.getScreenX(), event.getScreenY());
            event.consume();
        }
    }

    /**
     * Unpins a pinned tab when its pin is pressed, rather than letting the button under the pin close it.
     */
    private void unpinOnPress(MouseEvent event) {
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        for (Node node = event.getTarget() instanceof Node target ? target : null;
             node != null && node != getSkinnable(); node = node.getParent()) {
            if (node.getStyleClass().contains("tab-close-button")) {
                if (tabAt(node) instanceof EditorTab editor && editor.isPinned()) {
                    editor.setPinned(false);
                    event.consume();
                }
                return;
            }
        }
    }

    /**
     * Gives the tab whose header a node stands in, which the skin of the tab pane tags with its tab.
     *
     * @return the tab, or {@code null} for a node out of the headers, such as in the content of a tab
     */
    private @Nullable Tab tabAt(@Nullable Object target) {
        for (Node node = target instanceof Node start ? start : null; node != null && node != getSkinnable();
             node = node.getParent()) {
            if (node.getProperties().get(Tab.class) instanceof Tab tab) {
                return tab;
            }
        }
        return null;
    }

    private @Nullable Region headerArea() {
        for (Node child : getChildren()) {
            if (child instanceof Region region && child.getStyleClass().contains("tab-header-area")) {
                return region;
            }
        }
        return null;
    }

    private void showActions() {
        actionBar.getChildren().clear();
        ((ContentTabs) getSkinnable()).getActions()
                .forEach(action -> actionBar.getChildren().add(ActionButtons.create(action)));
        getSkinnable().requestLayout();
    }
}
