package com.chavaillaz.javafx.islands.workbench;

import static java.util.Comparator.comparing;
import static org.assertj.core.api.Assertions.assertThat;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.event.Event;
import javafx.event.EventType;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ContentTabs")
class ContentTabsTest {

    private final EditorTab first = new EditorTab("SO-10042", new Label("Ada Lovelace"));
    private final EditorTab second = new EditorTab("SO-10043", new Label("Edsger Dijkstra"));
    private final ContentTabs tabs = new ContentTabs(first, second);

    /**
     * Shows the tabs in a scene of a given width, styled and laid out twice, for the nodes skins add while laid out.
     */
    private Scene shown(double width) {
        Scene scene = new Scene(tabs, width, 300);
        for (int pass = 0; pass < 2; pass++) {
            tabs.applyCss();
            tabs.layout();
        }
        return scene;
    }

    private static Action action(String id, String text) {
        return Action.builder(id, text).icon(Icons.EDIT).handler(() -> { }).build();
    }

    /**
     * Gives the header of a tab, which the skin of the tab pane made.
     */
    private Node header(Tab tab) {
        return tabs.lookupAll(".tab").stream()
                .filter(node -> node.getProperties().get(Tab.class) == tab)
                .findFirst()
                .orElseThrow();
    }

    /**
     * Requests the menu of a node, as a click of the secondary button does.
     */
    private static void requestMenu(Node node) {
        node.fireEvent(new ContextMenuEvent(ContextMenuEvent.CONTEXT_MENU_REQUESTED, 0, 0, 100, 100, false, null));
    }

    /**
     * Presses, releases and clicks a button of the mouse on a node, as the user does.
     */
    private static void click(Node node, MouseButton button) {
        List<EventType<MouseEvent>> types = List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED,
                MouseEvent.MOUSE_CLICKED);
        for (EventType<MouseEvent> type : types) {
            node.fireEvent(new MouseEvent(type, 0, 0, 0, 0, button, 1, false, false, false, false,
                    button == MouseButton.PRIMARY && type == MouseEvent.MOUSE_PRESSED,
                    button == MouseButton.MIDDLE && type == MouseEvent.MOUSE_PRESSED,
                    false, false, false, true, null));
        }
    }

    @Test
    @DisplayName("Closes every tab and reorders them by dragging, unless told otherwise")
    void closesAndReordersTabs() {
        assertThat(tabs.getStyleClass()).contains("tab-pane", "content-tabs");
        assertThat(tabs.getTabClosingPolicy()).isEqualTo(TabPane.TabClosingPolicy.ALL_TABS);
        assertThat(tabs.getTabDragPolicy()).isEqualTo(TabPane.TabDragPolicy.REORDER);
        assertThat(tabs.getTabs()).containsExactly(first, second);
    }

    @Test
    @DisplayName("Shows the buttons of its actions at the end of the row of tabs, which leaves them the room")
    void showsActionsAtEnd() {
        tabs.getActions().setAll(action("test.edit", "Edit"), action("test.copy", "Copy"));
        shown(600);

        Node bar = tabs.lookup(".content-tabs-actions");
        Node header = tabs.lookup(".tab-header-area");
        assertThat(tabs.getSkin()).isInstanceOf(ContentTabsSkin.class);
        assertThat(bar.isVisible()).isTrue();
        assertThat(tabs.lookupAll(".content-tabs-actions > .action-button")).hasSize(2)
                .allMatch(ButtonBase.class::isInstance);
        Bounds barBounds = bar.getBoundsInParent();
        assertThat(barBounds.getMaxX()).isLessThanOrEqualTo(600);
        // The area of the tab headers ends with its padding, empty, its tabs and overflow button standing before it
        assertThat(header.getBoundsInParent().getMaxX() - ((Region) header).snappedRightInset())
                .isLessThanOrEqualTo(barBounds.getMinX());

        tabs.getActions().clear();
        tabs.layout();
        assertThat(bar.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Closes a tab as its close button does: asking it first, then telling it once closed")
    void closesTab() {
        SimpleBooleanProperty closed = new SimpleBooleanProperty();
        first.setOnCloseRequest(event -> event.consume());
        second.setOnClosed(event -> closed.set(true));

        assertThat(tabs.close(first)).isFalse();
        assertThat(tabs.getTabs()).contains(first);
        assertThat(tabs.close(second)).isTrue();
        assertThat(tabs.getTabs()).containsExactly(first);
        assertThat(closed.get()).isTrue();
        assertThat(tabs.close(second)).isFalse();
    }

    @Test
    @DisplayName("Leaves open a tab showing no close button, as the tab and the closing policy decide")
    void leavesUnclosableTabsOpen() {
        second.setClosable(false);
        assertThat(tabs.close(second)).isFalse();
        second.setClosable(true);
        second.setDisable(true);
        assertThat(tabs.close(second)).isFalse();
        second.setDisable(false);

        tabs.getSelectionModel().select(first);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        assertThat(tabs.close(first)).isFalse();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.SELECTED_TAB);
        assertThat(tabs.close(second)).isFalse();
        assertThat(tabs.getTabs()).containsExactly(first, second);

        assertThat(tabs.close(first)).isTrue();
        assertThat(tabs.getTabs()).containsExactly(second);
    }

    @Test
    @DisplayName("Closes the tab the middle button clicks, asking it once, unless it cannot be closed")
    void closesTabOnMiddleClick() {
        shown(600);
        IntegerProperty asked = new SimpleIntegerProperty();
        first.setOnCloseRequest(event -> {
            asked.set(asked.get() + 1);
            event.consume();
        });

        click(header(first), MouseButton.MIDDLE);
        assertThat(asked.get()).isEqualTo(1);
        assertThat(tabs.getTabs()).contains(first);
        second.setClosable(false);
        click(header(second), MouseButton.MIDDLE);
        assertThat(tabs.getTabs()).contains(second);
        second.setClosable(true);
        click(header(second), MouseButton.MIDDLE);
        assertThat(tabs.getTabs()).containsExactly(first);
    }

    @Test
    @DisplayName("Opens the menu of a tab without one of its own, closing tabs, and pinning an editor tab")
    void opensMenuOfTab() {
        Tab third = new Tab("SO-10044", new Label("Grace Hopper"));
        tabs.getTabs().add(third);
        Scene scene = shown(600);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        try {
            ContentTabsSkin skin = (ContentTabsSkin) tabs.getSkin();
            requestMenu(header(second));
            assertThat(skin.getMenu().isShowing()).isTrue();
            assertThat(skin.getMenu().getItems()).extracting(MenuItem::getText)
                    .containsExactly("Close", "Close Other Tabs", "Close Tabs to the Right", "Close All Tabs", null,
                            "Pin Tab");

            skin.getMenu().getItems().get(2).fire();
            assertThat(tabs.getTabs()).containsExactly(first, second);
            skin.fillMenu(second);
            assertThat(skin.getMenu().getItems().get(2).isDisable()).isTrue();
            skin.getMenu().getItems().get(1).fire();
            assertThat(tabs.getTabs()).containsExactly(second);

            Tab plain = new Tab("Untitled");
            tabs.getTabs().add(plain);
            skin.fillMenu(plain);
            assertThat(skin.getMenu().getItems()).extracting(MenuItem::getText)
                    .containsExactly("Close", "Close Other Tabs", "Close Tabs to the Right", "Close All Tabs");

            ContextMenu own = new ContextMenu(new MenuItem("Rename"));
            second.setContextMenu(own);
            skin.getMenu().hide();
            requestMenu(header(second));
            assertThat(skin.getMenu().isShowing()).isFalse();
            own.hide();
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Hides the menu of a tab once the user presses elsewhere, on another tab or in the content")
    void hidesMenuOnPressElsewhere() {
        Scene scene = shown(600);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        try {
            ContentTabsSkin skin = (ContentTabsSkin) tabs.getSkin();
            requestMenu(header(second));
            assertThat(skin.getMenu().isShowing()).isTrue();
            press(header(first));
            assertThat(skin.getMenu().isShowing()).isFalse();

            requestMenu(header(second));
            press(first.getContent());
            assertThat(skin.getMenu().isShowing()).isFalse();
        } finally {
            stage.hide();
        }
    }

    private static void press(Node node) {
        node.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1, false, false,
                false, false, true, false, false, false, false, true, null));
    }

    @Test
    @DisplayName("Moves a tab pinned after those pinned, keeping it open when the others close and its selection")
    void pinsTab() {
        EditorTab third = new EditorTab("SO-10044", new Label("Grace Hopper"));
        tabs.getTabs().add(third);
        tabs.getSelectionModel().select(third);

        third.setPinned(true);
        assertThat(tabs.getTabs()).containsExactly(third, first, second);
        assertThat(third.getStyleClass()).contains("pinned");
        assertThat(tabs.getSelectionModel().getSelectedItem()).isSameAs(third);
        second.pinnedProperty().bind(new SimpleBooleanProperty(true));
        assertThat(tabs.getTabs()).containsExactly(third, second, first);

        tabs.closeAll();
        assertThat(tabs.getTabs()).containsExactly(third, second);
        third.setPinned(false);
        assertThat(tabs.getTabs()).containsExactly(second, third);
        assertThat(third.getStyleClass()).doesNotContain("pinned");
        tabs.closeOthers(second);
        assertThat(tabs.getTabs()).containsExactly(second);

        second.pinnedProperty().unbind();
        tabs.getTabs().remove(second);
        second.setPinned(false);
        assertThat(tabs.getTabs()).isEmpty();
    }

    @Test
    @DisplayName("Moves a tab added out of place right after its addition, the pinned tabs standing first")
    void placesTabsAdded() {
        first.setPinned(true);
        EditorTab third = new EditorTab("SO-10044");
        EditorTab fourth = new EditorTab("SO-10045");
        fourth.setPinned(true);
        tabs.getSelectionModel().select(second);

        tabs.getTabs().add(0, third);
        tabs.getTabs().add(fourth);
        runLater();
        assertThat(tabs.getTabs()).containsExactly(first, fourth, third, second);
        assertThat(tabs.getSelectionModel().getSelectedItem()).isSameAs(second);
    }

    @Test
    @DisplayName("Moves the tabs back right after they were dragged out of place, the pinned tabs standing first")
    void placesTabsDragged() {
        EditorTab third = new EditorTab("SO-10044");
        tabs.getTabs().add(third);
        first.setPinned(true);
        tabs.getSelectionModel().select(third);

        // Sorted as a drag reorders them
        tabs.getTabs().sort(comparing(Tab::getText).reversed());
        runLater();
        assertThat(tabs.getTabs()).containsExactly(first, third, second);
        assertThat(tabs.getSelectionModel().getSelectedItem()).isSameAs(third);
    }

    /**
     * Lets the application thread run what it was told to run later, as it does once free.
     */
    private static void runLater() {
        Object done = new Object();
        Platform.runLater(() -> Platform.exitNestedEventLoop(done, null));
        Platform.enterNestedEventLoop(done);
    }

    @Test
    @DisplayName("Unpins a pinned tab from the pin standing for its close button, leaving it open")
    void unpinsFromPin() {
        shown(600);
        second.setPinned(true);
        tabs.layout();
        Node closeButton = header(second).lookup(".tab-close-button");

        closeButton.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1, false,
                false, false, false, true, false, false, false, false, true, null));
        assertThat(tabs.getTabs()).containsExactly(second, first);
        assertThat(second.isPinned()).isFalse();
    }

    @Test
    @DisplayName("Leaves a pin the application binds to its binding, the tab staying open from its pin and its menu")
    void leavesBoundPinToItsBinding() {
        shown(600);
        second.pinnedProperty().bind(new SimpleBooleanProperty(true));
        tabs.layout();
        Node closeButton = header(second).lookup(".tab-close-button");

        closeButton.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1, false,
                false, false, false, true, false, false, false, false, true, null));
        assertThat(tabs.getTabs()).containsExactly(second, first);
        assertThat(second.isPinned()).isTrue();
        ContentTabsSkin skin = (ContentTabsSkin) tabs.getSkin();
        skin.fillMenu(second);
        assertThat(skin.getMenu().getItems().getLast().isDisable()).isTrue();
        skin.fillMenu(first);
        assertThat(skin.getMenu().getItems().getLast().isDisable()).isFalse();
    }

    @Test
    @DisplayName("Leaves the close button of a tab not pinned closing it, and shows no menu out of the tabs")
    void leavesCloseButtonOfUnpinnedTabs() {
        Scene scene = shown(600);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        try {
            ContentTabsSkin skin = (ContentTabsSkin) tabs.getSkin();
            requestMenu(first.getContent());
            assertThat(skin.getMenu().isShowing()).isFalse();

            Node closeButton = header(first).lookup(".tab-close-button");
            closeButton.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.SECONDARY, 1,
                    false, false, false, false, false, false, true, false, false, true, null));
            assertThat(tabs.getTabs()).contains(first);
            closeButton.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                    false, false, false, false, true, false, false, false, false, true, null));
            assertThat(tabs.getTabs()).containsExactly(second);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Marks a tab holding changes not saved, asking before it closes whether to save them")
    void asksToSaveChanges() {
        SimpleBooleanProperty modified = new SimpleBooleanProperty(true);
        IntegerProperty saved = new SimpleIntegerProperty();
        SimpleBooleanProperty saving = new SimpleBooleanProperty(true);
        first.modifiedProperty().bind(modified);
        first.setSaver(() -> {
            saved.set(saved.get() + 1);
            return saving.get();
        });
        assertThat(first.getStyleClass()).contains("modified");
        List<ContentTabs.SaveChoice> answers = new ArrayList<>(List.of(ContentTabs.SaveChoice.CANCEL,
                ContentTabs.SaveChoice.SAVE, ContentTabs.SaveChoice.DISCARD, ContentTabs.SaveChoice.SAVE));
        List<Tab> asked = new ArrayList<>();
        tabs.setSavePrompt(tab -> {
            asked.add(tab);
            return answers.removeFirst();
        });

        assertThat(tabs.close(first)).isFalse();
        saving.set(false);
        assertThat(tabs.close(first)).isFalse();
        assertThat(saved.get()).isEqualTo(1);
        assertThat(asked).containsExactly(first, first);

        modified.set(false);
        assertThat(first.getStyleClass()).doesNotContain("modified");
        assertThat(tabs.close(first)).isTrue();
        assertThat(asked).hasSize(2);

        second.setModified(true);
        assertThat(tabs.close(second)).isTrue();
        assertThat(asked).hasSize(3);
    }

    @Test
    @DisplayName("Keeps open a tab told to save its changes without a saver, and asks nothing out of content tabs")
    void keepsTabWithoutSaverOpen() {
        first.setModified(true);
        tabs.setSavePrompt(tab -> ContentTabs.SaveChoice.SAVE);
        assertThat(tabs.close(first)).isFalse();

        EditorTab elsewhere = new EditorTab("SO-10044");
        elsewhere.setModified(true);
        new TabPane(elsewhere);
        Event request = new Event(elsewhere, elsewhere, Tab.TAB_CLOSE_REQUEST_EVENT);
        Event.fireEvent(elsewhere, request);
        assertThat(request.isConsumed()).isFalse();
    }

    @Test
    @DisplayName("Lets a tab closed go though the value of its changes outlives it")
    void releasesTabsClosed() {
        SimpleBooleanProperty modified = new SimpleBooleanProperty();
        EditorTab tab = new EditorTab("SO-10044");
        tab.modifiedProperty().bind(modified);
        tab.setPinned(true);
        tabs.getTabs().add(tab);
        WeakReference<Tab> closed = new WeakReference<>(tab);
        tabs.close(tab);
        tab = null;

        for (int attempt = 0; attempt < 10 && closed.get() != null; attempt++) {
            System.gc();
        }
        assertThat(closed.get()).isNull();
        modified.set(true);
    }

    @Test
    @DisplayName("Lets a tab closed from its menu go once the menu hides")
    void releasesTabsClosedFromMenu() throws InterruptedException {
        EditorTab tab = new EditorTab("SO-10044", new Label("Grace Hopper"));
        tabs.getTabs().add(tab);
        // Closed at once, rather than once its header shrank to nothing
        tabs.setStyle("-fx-close-tab-animation: none;");
        Scene scene = shown(600);
        Stage stage = new Stage();
        stage.setScene(scene);
        stage.show();
        try {
            ContentTabsSkin skin = (ContentTabsSkin) tabs.getSkin();
            requestMenu(header(tab));
            skin.getMenu().getItems().getFirst().fire();
            skin.getMenu().hide();
            assertThat(tabs.getTabs()).containsExactly(first, second);
            // Hidden, the menu acts on no tab
            skin.getMenu().getItems().get(3).fire();
            assertThat(tabs.getTabs()).containsExactly(first, second);

            WeakReference<Tab> closed = new WeakReference<>(tab);
            tab = null;
            // JavaFX lets go of the header and the content of a tab removed from the scene on the next pulses
            Object pulses = new Object();
            PauseTransition pause = new PauseTransition(Duration.millis(200));
            pause.setOnFinished(event -> Platform.exitNestedEventLoop(pulses, null));
            pause.play();
            Platform.enterNestedEventLoop(pulses);
            for (int attempt = 0; attempt < 20 && closed.get() != null; attempt++) {
                System.gc();
                Thread.sleep(20);
            }
            assertThat(closed.get()).isNull();
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Closes a tab without asking once its changes are saved")
    void closesTabsSaved() {
        first.setModified(true);
        tabs.setSavePrompt(tab -> ContentTabs.SaveChoice.CANCEL);
        assertThat(tabs.close(first)).isFalse();

        first.setModified(false);
        assertThat(first.getStyleClass()).doesNotContain("modified");
        assertThat(tabs.close(first)).isTrue();
    }

    @Test
    @DisplayName("Gives a tab without tooltip one giving its title, taken back once the tab leaves")
    void titlesTabs() {
        Tooltip own = new Tooltip("The order of Ada");
        Tab third = new Tab("SO-10044");
        third.setTooltip(own);
        tabs.getTabs().add(third);

        assertThat(first.getTooltip().getText()).isEqualTo("SO-10042");
        first.setText("SO-10042 (copy)");
        assertThat(first.getTooltip().getText()).isEqualTo("SO-10042 (copy)");
        assertThat(third.getTooltip()).isSameAs(own);

        tabs.getTabs().removeAll(first, third);
        assertThat(first.getTooltip()).isNull();
        assertThat(third.getTooltip()).isSameAs(own);
    }

    @Test
    @DisplayName("Gives a tab without title no tooltip until it gets one, an empty tooltip showing as an empty box")
    void titlesTabsOnceTitled() {
        Tab untitled = new Tab();
        tabs.getTabs().add(untitled);
        assertThat(untitled.getTooltip()).isNull();

        untitled.setText("SO-10044");
        assertThat(untitled.getTooltip()).isNotNull()
                .satisfies(tooltip -> assertThat(tooltip.getText()).isEqualTo("SO-10044"));
        untitled.setText("");
        assertThat(untitled.getTooltip()).isNull();

        tabs.getTabs().remove(untitled);
        untitled.setText("SO-10045");
        assertThat(untitled.getTooltip()).isNull();
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        tabs.getActions().add(action("test.edit", "Edit"));
        shown(600);
        tabs.setSkin(new ContentTabsSkin(tabs));

        assertThat(tabs.lookupAll(".content-tabs-actions")).hasSize(1);
    }
}
