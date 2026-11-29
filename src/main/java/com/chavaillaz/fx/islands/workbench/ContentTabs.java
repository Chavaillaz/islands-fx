package com.chavaillaz.fx.islands.workbench;

import java.util.ArrayList;
import java.util.List;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.scene.control.Skin;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

import com.chavaillaz.fx.islands.action.Action;

/**
 * The tabs of the content of the window, as an editor shows the files it opened: a tab for each item open, closed by
 * its button or the middle button of the mouse, and moved by dragging it. The close button shows on the tab under the
 * mouse and on the selected one. The buttons of the actions applying to the content stand at the end of the row of
 * tabs, which stands as high as the header of a tool window.
 * <p>
 * The menu of a tab closes it, the others, those on its right or all of them, and {@link #setPinned(Tab, boolean)
 * pins} it.
 * <p>
 * It is a {@link TabPane}, closing every tab and reordering them unless told otherwise, whose tabs are those of
 * JavaFX. It carries the style classes {@code tab-pane} and {@code content-tabs}, the bar of its actions
 * {@code content-tabs-actions}, and its tabs {@code pinned}. Lists, tables and trees filling a tab are left without
 * a frame, as in an island.
 */
public final class ContentTabs extends TabPane {

    /** The style class of a pinned tab. */
    static final String PINNED = "pinned";

    private final ObservableList<Action> actions = FXCollections.observableArrayList();

    /**
     * Creates the tabs of no item open yet.
     */
    public ContentTabs() {
        getStyleClass().add("content-tabs");
        setTabClosingPolicy(TabClosingPolicy.ALL_TABS);
        setTabDragPolicy(TabDragPolicy.REORDER);
    }

    /**
     * Creates the tabs of the items open.
     *
     * @param tabs the tabs, in their order
     */
    public ContentTabs(Tab... tabs) {
        this();
        getTabs().addAll(tabs);
    }

    /**
     * Gives the actions applying to the content, whose buttons stand at the end of the row of tabs.
     *
     * @return the modifiable list of the actions, in the order of their buttons
     */
    public ObservableList<Action> getActions() {
        return actions;
    }

    /**
     * Closes a tab as its close button does, such as from an action closing the item selected. A tab showing no close
     * button, as the tab and the closing policy decide, stays open; another one is asked first, through its close
     * request handler, which keeps it open by consuming the event, then told once closed, through its closed handler.
     *
     * @param tab the tab
     * @return {@code true} when the tab closed, {@code false} when kept open or not one of these tabs
     */
    public boolean close(Tab tab) {
        if (!getTabs().contains(tab) || !canClose(tab)) {
            return false;
        }
        Event request = new Event(tab, tab, Tab.TAB_CLOSE_REQUEST_EVENT);
        Event.fireEvent(tab, request);
        if (request.isConsumed()) {
            return false;
        }
        getTabs().remove(tab);
        if (tab.getOnClosed() != null) {
            Event.fireEvent(tab, new Event(Tab.CLOSED_EVENT));
        }
        return true;
    }

    /**
     * Closes the tabs but one and those pinned, each as {@link #close(Tab)} does.
     *
     * @param kept the tab staying open
     */
    public void closeOthers(Tab kept) {
        closeEach(getTabs().stream().filter(tab -> tab != kept).toList());
    }

    /**
     * Closes the tabs on the right of one, but those pinned, each as {@link #close(Tab)} does.
     *
     * @param tab the tab staying open, with those on its left
     */
    public void closeToTheRight(Tab tab) {
        int index = getTabs().indexOf(tab);
        if (index >= 0) {
            closeEach(List.copyOf(getTabs().subList(index + 1, getTabs().size())));
        }
    }

    /**
     * Closes every tab but those pinned, each as {@link #close(Tab)} does.
     */
    public void closeAll() {
        closeEach(List.copyOf(getTabs()));
    }

    /**
     * Pins or unpins a tab: pinned, it stands after the tabs pinned before it, a pin standing for its close button,
     * and stays open when the others close; unpinned, it stands first among the tabs not pinned.
     *
     * @param tab    one of these tabs
     * @param pinned {@code true} to pin it
     */
    public void setPinned(Tab tab, boolean pinned) {
        if (!getTabs().contains(tab) || pinned(tab) == pinned) {
            return;
        }
        if (pinned) {
            tab.getStyleClass().add(PINNED);
        } else {
            tab.getStyleClass().remove(PINNED);
        }
        List<Tab> order = new ArrayList<>(getTabs());
        order.remove(tab);
        order.add((int) order.stream().filter(ContentTabs::pinned).count(), tab);
        if (!order.equals(getTabs())) {
            Tab selected = getSelectionModel().getSelectedItem();
            // Set all at once, so that the tab moves rather than closing and opening again
            getTabs().setAll(order);
            getSelectionModel().select(selected);
        }
    }

    /**
     * Tells whether a tab is pinned.
     *
     * @param tab the tab
     * @return {@code true} when pinned
     */
    public boolean isPinned(Tab tab) {
        return pinned(tab);
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new ContentTabsSkin(this);
    }

    /**
     * Tells whether the user can close a tab, its close button showing: a tab closable and enabled, under a policy
     * closing every tab, or the selected one only.
     */
    boolean canClose(Tab tab) {
        boolean closable = tab.isClosable() && !tab.isDisabled();
        return switch (getTabClosingPolicy()) {
            case ALL_TABS -> closable;
            case SELECTED_TAB -> closable && tab.isSelected();
            case UNAVAILABLE -> false;
        };
    }

    /**
     * Closes some tabs, but those pinned, each asked first, a tab kept open leaving the others to close.
     */
    private void closeEach(List<Tab> tabs) {
        tabs.stream().filter(tab -> !pinned(tab)).forEach(this::close);
    }

    private static boolean pinned(Tab tab) {
        return tab.getStyleClass().contains(PINNED);
    }
}
