package com.chavaillaz.fx.islands.workbench;

import static java.util.Comparator.comparing;
import static javafx.collections.FXCollections.observableArrayList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Skin;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;
import javafx.util.Subscription;

import com.chavaillaz.fx.islands.action.Action;
import com.chavaillaz.fx.islands.internal.Texts;

/**
 * The tabs of the content of the window, as an editor shows the files it opened: a tab for each item open, closed by
 * its button or the middle button of the mouse, and moved by dragging it. The close button shows on the tab under the
 * mouse and on the selected one. The buttons of the actions applying to the content stand at the end of the row of
 * tabs, which stands as high as the header of a tool window.
 * <p>
 * The menu of a tab closes it, the others, those on its right or all of them, and pins an {@link EditorTab}, which
 * moves among the tabs as it is pinned or unpinned. The pinned tabs stand before the others: a tab added out of place
 * moves there right after its addition. An editor tab holding changes not saved asks whether to save them before it
 * closes. A long title ends with an ellipsis, the tooltip of the tab giving it whole unless the tab has a tooltip of
 * its own.
 * <p>
 * It is a {@link TabPane}, closing every tab and reordering them unless told otherwise, holding editor tabs or the tabs
 * of JavaFX. It carries the style classes {@code tab-pane} and {@code content-tabs}, and the bar of its actions
 * {@code content-tabs-actions}. Lists, tables and trees filling a tab are left without a frame, as in an island.
 */
public final class ContentTabs extends TabPane {

    /** The key keeping, in the properties of a tab, the tooltip this class gave it. */
    private static final String TOOLTIP_KEY = ContentTabs.class.getName() + ".tooltip";

    private final ObservableList<Action> actions = observableArrayList();
    private final Map<EditorTab, Subscription> pinning = new HashMap<>();
    private Function<EditorTab, SaveChoice> savePrompt = this::askToSave;

    /**
     * Creates the tabs of no item open yet.
     */
    public ContentTabs() {
        getStyleClass().add("content-tabs");
        setTabClosingPolicy(TabClosingPolicy.ALL_TABS);
        setTabDragPolicy(TabDragPolicy.REORDER);
        getTabs().addListener((ListChangeListener<Tab>) change -> {
            boolean added = false;
            while (change.next()) {
                change.getRemoved().stream().filter(tab -> !getTabs().contains(tab)).forEach(this::forget);
                change.getAddedSubList().forEach(this::follow);
                added |= change.wasAdded();
            }
            if (added && !pinnedFirst().equals(getTabs())) {
                // The tabs cannot move while the list tells of their addition
                Platform.runLater(() -> reorder(pinnedFirst()));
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
     * Asks whether to save the changes of a tab before it closes, saving them when told to.
     *
     * @return {@code true} when the tab can close: its changes saved, or left out
     */
    boolean mayClose(EditorTab tab) {
        return switch (savePrompt.apply(tab)) {
            case SAVE -> save(tab);
            case DISCARD -> true;
            case CANCEL -> false;
        };
    }

    /**
     * Replaces the question asked before closing a tab holding changes not saved, for the tests to answer it.
     */
    void setSavePrompt(Function<EditorTab, SaveChoice> savePrompt) {
        this.savePrompt = savePrompt;
    }

    /**
     * Tells whether a tab is a pinned editor tab, which stays open when the others close.
     */
    static boolean isPinned(Tab tab) {
        return tab instanceof EditorTab editor && editor.isPinned();
    }

    /**
     * Closes some tabs, but those pinned, each asked first, a tab kept open leaving the others to close.
     */
    private void closeEach(List<Tab> tabs) {
        tabs.stream().filter(tab -> !isPinned(tab)).forEach(this::close);
    }

    /**
     * Gives a tab added its tooltip, and moves an editor tab as it is pinned or unpinned from then on.
     */
    private void follow(Tab tab) {
        title(tab);
        if (tab instanceof EditorTab editor && !pinning.containsKey(editor)) {
            pinning.put(editor, editor.pinnedProperty().subscribe((wasPinned, pinned) -> place(editor)));
        }
    }

    /**
     * Takes back what was given to a tab leaving.
     */
    private void forget(Tab tab) {
        untitle(tab);
        if (tab instanceof EditorTab editor) {
            Subscription following = pinning.remove(editor);
            if (following != null) {
                following.unsubscribe();
            }
        }
    }

    /**
     * Moves a tab pinned after the tabs pinned before it, or a tab unpinned first among those not pinned.
     */
    private void place(EditorTab tab) {
        List<Tab> order = new ArrayList<>(getTabs());
        order.remove(tab);
        order.add((int) order.stream().filter(ContentTabs::isPinned).count(), tab);
        reorder(order);
    }

    /**
     * Gives the tabs, the pinned ones first, each keeping its place among its own.
     */
    private List<Tab> pinnedFirst() {
        return getTabs().stream().sorted(comparing(ContentTabs::isPinned).reversed()).toList();
    }

    /**
     * Puts the tabs in another order, keeping the one selected.
     */
    private void reorder(List<Tab> order) {
        if (!order.equals(getTabs())) {
            Tab selected = getSelectionModel().getSelectedItem();
            // Set all at once, so that the tabs move rather than closing and opening again
            getTabs().setAll(order);
            getSelectionModel().select(selected);
        }
    }

    private SaveChoice askToSave(EditorTab tab) {
        ButtonType save = new ButtonType(Texts.get("tabs.save"), ButtonData.YES);
        ButtonType discard = new ButtonType(Texts.get("tabs.discard"), ButtonData.NO);
        ButtonType cancel = new ButtonType(Texts.get("cancel"), ButtonData.CANCEL_CLOSE);
        // Without a saver, the user chooses between losing the changes and keeping the tab open
        ButtonType[] choices = tab.getSaver() == null
                ? new ButtonType[] {discard, cancel}
                : new ButtonType[] {save, discard, cancel};
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, Texts.get("tabs.unsaved"), choices);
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

    /**
     * Saves the changes of a tab through its saver.
     *
     * @return {@code true} when the saver saved them, {@code false} when it failed or the tab has none
     */
    static boolean save(EditorTab tab) {
        BooleanSupplier saver = tab.getSaver();
        return saver != null && saver.getAsBoolean();
    }

    /**
     * Gives a tab without tooltip one giving its title, which a long title ends with an ellipsis, while it has a title:
     * a tooltip of no text shows as an empty box.
     */
    private static void title(Tab tab) {
        if (tab.getTooltip() == null && !tab.getProperties().containsKey(TOOLTIP_KEY)) {
            Tooltip tooltip = new Tooltip();
            tooltip.textProperty().bind(tab.textProperty());
            Subscription showing = tab.textProperty().subscribe(title -> {
                boolean titled = title != null && !title.isEmpty();
                if (titled && tab.getTooltip() == null) {
                    tab.setTooltip(tooltip);
                } else if (!titled && tab.getTooltip() == tooltip) {
                    tab.setTooltip(null);
                }
            });
            tab.getProperties().put(TOOLTIP_KEY, new Titling(tooltip, showing));
        }
    }

    /**
     * Takes back the tooltip given to a tab leaving, unless the application gave it another one.
     */
    private static void untitle(Tab tab) {
        if (tab.getProperties().remove(TOOLTIP_KEY) instanceof Titling titling) {
            titling.showing().unsubscribe();
            if (tab.getTooltip() == titling.tooltip()) {
                tab.setTooltip(null);
            }
        }
    }

    /**
     * The tooltip given to a tab, and what shows it while the tab has a title.
     */
    private record Titling(Tooltip tooltip, Subscription showing) {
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
