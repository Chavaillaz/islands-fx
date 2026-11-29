package com.chavaillaz.fx.islands.workbench;

import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Skin;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;

import com.chavaillaz.fx.islands.action.Action;
import com.chavaillaz.fx.islands.internal.Texts;

/**
 * The tabs of the content of the window, as an editor shows the files it opened: a tab for each item open, closed by
 * its button or the middle button of the mouse, and moved by dragging it. The close button shows on the tab under the
 * mouse and on the selected one. The buttons of the actions applying to the content stand at the end of the row of
 * tabs, which stands as high as the header of a tool window.
 * <p>
 * The menu of a tab closes it, the others, those on its right or all of them, and {@link #setPinned(Tab, boolean)
 * pins} it. A tab whose changes are {@link #trackChanges(Tab, ObservableBooleanValue, BooleanSupplier) tracked} asks
 * whether to save them before it closes. A long title ends with an ellipsis, the tooltip of the tab giving it whole
 * unless the tab has a tooltip of its own.
 * <p>
 * It is a {@link TabPane}, closing every tab and reordering them unless told otherwise, whose tabs are those of
 * JavaFX. It carries the style classes {@code tab-pane} and {@code content-tabs}, the bar of its actions
 * {@code content-tabs-actions}, and its tabs {@code pinned} and {@code modified}. Lists, tables and trees filling a tab
 * are left without a frame, as in an island.
 */
public final class ContentTabs extends TabPane {

    /** The style class of a pinned tab. */
    static final String PINNED = "pinned";

    /** The style class of a tab holding changes not saved. */
    static final String MODIFIED = "modified";

    /** The key keeping, in the properties of a tab, the tooltip this class gave it. */
    private static final String TOOLTIP_KEY = ContentTabs.class.getName() + ".tooltip";

    /** The key keeping, in the properties of a tab, how its changes are tracked. */
    private static final String CHANGES_KEY = ContentTabs.class.getName() + ".changes";

    private final ObservableList<Action> actions = FXCollections.observableArrayList();
    private Function<Tab, SaveChoice> savePrompt = this::askToSave;

    /**
     * Creates the tabs of no item open yet.
     */
    public ContentTabs() {
        getStyleClass().add("content-tabs");
        setTabClosingPolicy(TabClosingPolicy.ALL_TABS);
        setTabDragPolicy(TabDragPolicy.REORDER);
        getTabs().addListener((ListChangeListener<Tab>) change -> {
            while (change.next()) {
                change.getRemoved().stream().filter(tab -> !getTabs().contains(tab)).forEach(ContentTabs::untitle);
                change.getAddedSubList().forEach(ContentTabs::title);
            }
        });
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

    /**
     * Tracks the changes of a tab, such as those of the document it edits: while they are not saved, a dot stands for
     * its close button, and closing the tab asks the user whether to save them, which the saver does, telling whether
     * it saved them. Tracking a tab again replaces what was tracked before.
     *
     * @param tab      the tab
     * @param modified whether the tab holds changes not saved
     * @param saver    saves the changes, telling whether it did, the tab closing then
     */
    public static void trackChanges(Tab tab, ObservableBooleanValue modified, BooleanSupplier saver) {
        requireNonNull(saver, "saver");
        untrackChanges(tab);
        EventHandler<Event> onCloseRequest = event -> {
            if (modified.get() && tab.getTabPane() instanceof ContentTabs tabs && !tabs.mayClose(tab, saver)) {
                event.consume();
            }
        };
        tab.addEventHandler(Tab.TAB_CLOSE_REQUEST_EVENT, onCloseRequest);
        ChangeListener<Boolean> marking = (observable, previous, current) -> mark(tab, current);
        // Followed weakly, so that a value outliving the tab, such as the state of a document, does not hold it
        WeakChangeListener<Boolean> weakMarking = new WeakChangeListener<>(marking);
        modified.addListener(weakMarking);
        mark(tab, modified.get());
        tab.getProperties().put(CHANGES_KEY, new Tracking(modified, marking, weakMarking, onCloseRequest));
    }

    /**
     * Stops tracking the changes of a tab, which then closes without asking.
     *
     * @param tab the tab
     */
    public static void untrackChanges(Tab tab) {
        if (tab.getProperties().remove(CHANGES_KEY) instanceof Tracking tracking) {
            tracking.modified().removeListener(tracking.weakMarking());
            tab.removeEventHandler(Tab.TAB_CLOSE_REQUEST_EVENT, tracking.onCloseRequest());
            mark(tab, false);
        }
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
     * Replaces the question asked before closing a tab holding changes not saved, for the tests to answer it.
     */
    void setSavePrompt(Function<Tab, SaveChoice> savePrompt) {
        this.savePrompt = savePrompt;
    }

    /**
     * Closes some tabs, but those pinned, each asked first, a tab kept open leaving the others to close.
     */
    private void closeEach(List<Tab> tabs) {
        tabs.stream().filter(tab -> !pinned(tab)).forEach(this::close);
    }

    /**
     * Asks whether to save the changes of a tab before it closes, saving them when told to.
     *
     * @return {@code true} when the tab can close: its changes saved, or left out
     */
    private boolean mayClose(Tab tab, BooleanSupplier saver) {
        return switch (savePrompt.apply(tab)) {
            case SAVE -> saver.getAsBoolean();
            case DISCARD -> true;
            case CANCEL -> false;
        };
    }

    private SaveChoice askToSave(Tab tab) {
        ButtonType save = new ButtonType(Texts.get("tabs.save"), ButtonData.YES);
        ButtonType discard = new ButtonType(Texts.get("tabs.discard"), ButtonData.NO);
        ButtonType cancel = new ButtonType(Texts.get("cancel"), ButtonData.CANCEL_CLOSE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, Texts.get("tabs.unsaved"), save, discard, cancel);
        alert.setHeaderText(Texts.format("tabs.saveChanges", tab.getText()));
        Scene scene = getScene();
        if (scene != null && scene.getWindow() != null) {
            alert.initOwner(scene.getWindow());
        }
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isEmpty() || answer.get() == cancel) {
            return SaveChoice.CANCEL;
        }
        return answer.get() == save ? SaveChoice.SAVE : SaveChoice.DISCARD;
    }

    private static boolean pinned(Tab tab) {
        return tab.getStyleClass().contains(PINNED);
    }

    private static void mark(Tab tab, boolean modified) {
        if (!modified) {
            tab.getStyleClass().remove(MODIFIED);
        } else if (!tab.getStyleClass().contains(MODIFIED)) {
            tab.getStyleClass().add(MODIFIED);
        }
    }

    /**
     * Gives a tab without tooltip one giving its title, which a long title ends with an ellipsis.
     */
    private static void title(Tab tab) {
        if (tab.getTooltip() == null) {
            Tooltip tooltip = new Tooltip();
            tooltip.textProperty().bind(tab.textProperty());
            tab.setTooltip(tooltip);
            tab.getProperties().put(TOOLTIP_KEY, tooltip);
        }
    }

    /**
     * Takes back the tooltip given to a tab leaving, unless the application gave it another one.
     */
    private static void untitle(Tab tab) {
        Object tooltip = tab.getProperties().remove(TOOLTIP_KEY);
        if (tooltip != null && tab.getTooltip() == tooltip) {
            tab.setTooltip(null);
        }
    }

    /**
     * How the changes of a tab are tracked: the tab holds the listener marking it, which the value of its changes
     * follows weakly.
     */
    private record Tracking(ObservableBooleanValue modified, ChangeListener<Boolean> marking,
                            WeakChangeListener<Boolean> weakMarking, EventHandler<Event> onCloseRequest) {
    }

    /**
     * What the user chooses to do of the changes of a tab closing.
     */
    enum SaveChoice {

        /** Saves the changes, then closes the tab. */
        SAVE,

        /** Closes the tab, the changes lost. */
        DISCARD,

        /** Keeps the tab open. */
        CANCEL
    }
}
