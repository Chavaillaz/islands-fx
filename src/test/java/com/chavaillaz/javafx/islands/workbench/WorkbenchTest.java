package com.chavaillaz.javafx.islands.workbench;

import static java.util.Comparator.comparing;
import static javafx.collections.FXCollections.observableArrayList;
import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.event.EventType;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;
import javafx.util.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionMenus;
import com.chavaillaz.javafx.islands.control.SearchField;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Workbench")
class WorkbenchTest {

    private final Workbench workbench = new Workbench(false);
    private final Stage stage = new Stage();

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    /**
     * Makes the workbench the scene of the stage, styled and laid out, its window not shown.
     */
    private Scene scene() {
        Scene scene = workbench.createScene(stage);
        workbench.applyCss();
        workbench.resize(1200, 800);
        workbench.layout();
        return scene;
    }

    /**
     * Makes the workbench the scene of the stage, shown, so that the focus can move.
     */
    private Scene shown() {
        Scene scene = workbench.createScene(stage);
        stage.setWidth(1200);
        stage.setHeight(800);
        stage.show();
        workbench.applyCss();
        workbench.layout();
        return scene;
    }

    private WorkbenchSkin skin() {
        return (WorkbenchSkin) workbench.getSkin();
    }

    private static ToolWindow toolWindow(String id, ToolWindowAnchor anchor) {
        return ToolWindow.builder(id, id, Icons.RECORDS, new StackPane()).anchor(anchor).build();
    }

    private static Action action(String id, String accelerator, Runnable handler) {
        return Action.builder(id, id).accelerator(keyCombination(accelerator)).handler(handler).build();
    }

    /**
     * Presses keys with the control key down where the focus stands, or else on the workbench.
     */
    private static void pressControl(Scene scene, KeyCode code) {
        Node target = scene.getFocusOwner() == null ? scene.getRoot() : scene.getFocusOwner();
        target.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, true, false, false));
    }

    private static void mouse(Node node, EventType<MouseEvent> type, double sceneX, double sceneY) {
        node.fireEvent(new MouseEvent(type, sceneX, sceneY, sceneX, sceneY, MouseButton.PRIMARY, 1, false, false,
                false, false, type != MouseEvent.MOUSE_RELEASED, false, false, false, false, false, null));
    }

    @Test
    @DisplayName("Lays out the toolbar, the stripes, the islands and the status bar, taking no focus")
    void laysOutItsParts() {
        scene();
        BorderPane layout = (BorderPane) workbench.getChildrenUnmodifiable().getFirst();

        assertThat(workbench.getStyleClass()).contains("workbench");
        assertThat(workbench.isFocusTraversable()).isFalse();
        assertThat(layout.getTop()).isSameAs(workbench.getMainToolbar());
        assertThat(layout.getBottom()).isSameAs(workbench.getStatusBar());
        assertThat(layout.getCenter()).isSameAs(skin().getIslands());
        assertThat(skin().getStripe(Side.LEFT).isVisible()).isFalse();
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isFalse();
        assertThat(workbench.getChildrenUnmodifiable())
                .contains(workbench.getNotifications(), workbench.getSearch());
    }

    @Test
    @DisplayName("Shows the content in the island in the middle")
    void showsContentInMiddle() {
        StackPane content = new StackPane();
        workbench.setContent(content);

        assertThat(workbench.getContent()).isSameAs(content);
        assertThat(content.getParent()).isInstanceOfSatisfying(Island.class,
                island -> assertThat(island.getStyleClass()).contains("island", "content-island"));
        workbench.contentProperty().set(null);
        assertThat(content.getParent()).isNull();
    }

    @Test
    @DisplayName("Docks a tool window in an island headed by its title and actions, its button on the stripe")
    void docksToolWindow() {
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH).handler(() -> { }).build();
        StackPane content = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("records", "Orders", Icons.RECORDS, content)
                .actions(refresh)
                .build();
        workbench.getToolWindows().add(toolWindow);
        scene();

        assertThat(skin().getStripe(Side.LEFT).isVisible()).isTrue();
        assertThat(skin().getIslands().getPseudoClassStates()).contains(PseudoClass.getPseudoClass("left-stripe"));
        BorderPane layout = (BorderPane) content.getParent();
        HBox header = (HBox) layout.getTop();
        assertThat(header.getStyleClass()).contains("tool-window-header");
        assertThat(((Label) header.getChildren().getFirst()).getText()).isEqualTo("Orders");
        assertThat(header.getChildren()).filteredOn(ButtonBase.class::isInstance).hasSize(2);
        assertThat(skin().getButton(toolWindow).getStyleClass()).contains("stripe-button");

        ((ButtonBase) header.getChildren().getLast()).fire();
        assertThat(toolWindow.isVisible()).isFalse();
        assertThat(layout.getParent().isManaged()).isFalse();
    }

    @Test
    @DisplayName("Follows the title and the actions of a tool window, their shortcuts included, as they change")
    void followsToolWindowChanges() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH)
                .accelerator(keyCombination("Ctrl+R")).handler(() -> refreshed.set(true)).build();
        StackPane content = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("problems", "Problems", Icons.WARNING, content).build();
        workbench.getToolWindows().add(toolWindow);
        Scene scene = scene();
        HBox header = (HBox) ((BorderPane) content.getParent()).getTop();

        toolWindow.setTitle("Problems (3)");
        toolWindow.getActions().add(refresh);
        assertThat(((Label) header.getChildren().getFirst()).getText()).isEqualTo("Problems (3)");
        assertThat(skin().getButton(toolWindow).getTooltip().getText()).startsWith("Problems (3)");
        assertThat(header.getChildren()).filteredOn(ButtonBase.class::isInstance).hasSize(2);
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isTrue();

        refreshed.set(false);
        toolWindow.getActions().remove(refresh);
        assertThat(header.getChildren()).filteredOn(ButtonBase.class::isInstance).hasSize(1);
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isFalse();
    }

    @Test
    @DisplayName("Follows the content of a tool window as it changes, letting the former one go")
    void followsToolWindowContent() {
        StackPane first = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("properties", "Properties", Icons.PROPERTY, first).build();
        workbench.getToolWindows().add(toolWindow);
        scene();
        BorderPane layout = (BorderPane) first.getParent();

        StackPane second = new StackPane();
        toolWindow.setContent(second);
        assertThat(layout.getCenter()).isSameAs(second);
        assertThat(first.getParent()).isNull();

        workbench.getToolWindows().remove(toolWindow);
        assertThat(second.getParent()).isNull();
    }

    @Test
    @DisplayName("Creates the content of a tool window the first time it shows in the window")
    void createsContentOnFirstShow() {
        List<StackPane> created = new ArrayList<>();
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, () -> {
            StackPane content = new StackPane();
            created.add(content);
            return content;
        }).anchor(ToolWindowAnchor.BOTTOM).build();
        ToolWindow problems = ToolWindow.builder("problems", "Problems", Icons.WARNING, StackPane::new).build();
        workbench.getToolWindows().addAll(log, problems);
        log.setVisible(false);
        assertThat(problems.getContent()).isNull();

        scene();
        assertThat(created).isEmpty();
        assertThat(problems.getContent()).isNotNull();

        log.getToggleAction().perform();
        assertThat(created).singleElement().satisfies(content -> {
            assertThat(log.getContent()).isSameAs(content);
            assertThat(content.getScene()).isNotNull();
        });
        log.getToggleAction().perform();
        log.getToggleAction().perform();
        assertThat(created).hasSize(1);
    }

    @Test
    @DisplayName("Creates no content on first show for a tool window given one meanwhile")
    void keepsContentGivenBeforeFirstShow() {
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, () -> {
            throw new AssertionError("The content given is replaced");
        }).build();
        StackPane given = new StackPane();
        log.setContent(given);
        workbench.getToolWindows().add(log);
        scene();

        assertThat(log.getContent()).isSameAs(given);
        assertThat(given.getScene()).isNotNull();
    }

    @Test
    @DisplayName("Creates no content on first show for a tool window whose content the application binds")
    void leavesBoundContentToItsBinding() {
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, () -> {
            throw new AssertionError("The content bound is left to its binding");
        }).build();
        log.contentProperty().bind(new SimpleObjectProperty<>());
        workbench.getToolWindows().add(log);
        List<Throwable> failures = new ArrayList<>();
        Thread thread = Thread.currentThread();
        Thread.UncaughtExceptionHandler handler = thread.getUncaughtExceptionHandler();
        thread.setUncaughtExceptionHandler((failed, failure) -> failures.add(failure));
        try {
            scene();
        } finally {
            thread.setUncaughtExceptionHandler(handler);
        }
        assertThat(failures).isEmpty();
        assertThat(log.getContent()).isNull();
    }

    @Test
    @DisplayName("Moves the focus into a tool window the user shows, and back to the content once hidden or removed")
    void movesFocusIntoToolWindow() {
        ListView<String> list = new ListView<>();
        Button editor = new Button("Editor");
        ToolWindow toolWindow = ToolWindow.builder("search", "Search", Icons.SEARCH, new VBox(new Label("Found"), list))
                .build();
        workbench.getToolWindows().add(toolWindow);
        toolWindow.setVisible(false);
        workbench.setContent(new StackPane(editor));
        Scene scene = shown();

        editor.requestFocus();
        toolWindow.getToggleAction().perform();
        assertThat(toolWindow.isVisible()).isTrue();
        assertThat(scene.getFocusOwner()).isSameAs(list);

        toolWindow.getToggleAction().perform();
        assertThat(toolWindow.isVisible()).isFalse();
        assertThat(scene.getFocusOwner()).isSameAs(editor);

        toolWindow.setVisible(true);
        assertThat(scene.getFocusOwner()).isSameAs(editor);

        list.requestFocus();
        workbench.getToolWindows().remove(toolWindow);
        assertThat(scene.getFocusOwner()).isSameAs(editor);
    }

    @Test
    @DisplayName("Lets a node an island dropped go, though it held the focus there last")
    void letsNodesDroppedGo() throws InterruptedException {
        TextField editor = new TextField();
        VBox content = new VBox(editor);
        workbench.setContent(content);
        TextField search = new TextField();
        workbench.getMainToolbar().getRightItems().add(search);
        Scene scene = shown();
        editor.requestFocus();
        // The content remembers the editor, to give it the focus back
        search.requestFocus();
        assertThat(scene.getFocusOwner()).isSameAs(search);
        WeakReference<TextField> dropped = new WeakReference<>(editor);
        content.getChildren().remove(editor);
        editor = null;

        // JavaFX lets go of a node removed from the scene on the next pulses
        Object pulses = new Object();
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(event -> Platform.exitNestedEventLoop(pulses, null));
        pause.play();
        Platform.enterNestedEventLoop(pulses);
        for (int attempt = 0; attempt < 20 && dropped.get() != null; attempt++) {
            System.gc();
            Thread.sleep(20);
        }
        assertThat(dropped.get()).isNull();
    }

    @Test
    @DisplayName("Gives the focus back to the content on Escape in a tool window, which Shift+Escape hides as well")
    void escapesToContent() {
        ListView<String> list = new ListView<>();
        Button editor = new Button("Editor");
        ToolWindow toolWindow = ToolWindow.builder("search", "Search", Icons.SEARCH, list).build();
        workbench.getToolWindows().add(toolWindow);
        workbench.setContent(new StackPane(editor));
        Scene scene = shown();

        list.requestFocus();
        list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
        assertThat(scene.getFocusOwner()).isSameAs(editor);
        assertThat(toolWindow.isVisible()).isTrue();

        list.requestFocus();
        list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, true, false, false, false));
        assertThat(scene.getFocusOwner()).isSameAs(editor);
        assertThat(toolWindow.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Leaves the escape key with a modifier, and the one of a cell edited, to the tool window")
    void leavesOtherEscapesToToolWindow() {
        TableView<String> table = new TableView<>(observableArrayList("SO-10042"));
        TableColumn<String, String> number = new TableColumn<>("Number");
        number.setCellValueFactory(cell -> new ReadOnlyStringWrapper(cell.getValue()));
        number.setCellFactory(TextFieldTableCell.forTableColumn());
        table.getColumns().add(number);
        table.setEditable(true);
        Button editor = new Button("Editor");
        ToolWindow toolWindow = ToolWindow.builder("orders", "Orders", Icons.RECORDS, table).build();
        workbench.getToolWindows().add(toolWindow);
        workbench.setContent(new StackPane(editor));
        Scene scene = shown();

        table.requestFocus();
        table.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, true, false, false));
        assertThat(scene.getFocusOwner()).isSameAs(table);

        table.edit(0, number);
        table.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
        assertThat(toolWindow.isVisible()).isTrue();
        assertThat(scene.getFocusOwner()).isNotSameAs(editor);
    }

    @Test
    @DisplayName("Leaves the escape key to a search field of a tool window clearing its text")
    void leavesEscapeToSearchField() {
        SearchField search = new SearchField();
        search.setText("SO-1004");
        Button editor = new Button("Editor");
        workbench.getToolWindows().add(ToolWindow.builder("search", "Search", Icons.SEARCH, new VBox(search)).build());
        workbench.setContent(new StackPane(editor));
        Scene scene = shown();

        search.requestFocus();
        search.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
        assertThat(search.getText()).isEmpty();
        assertThat(scene.getFocusOwner()).isSameAs(search);

        search.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
        assertThat(scene.getFocusOwner()).isSameAs(editor);
    }

    @Test
    @DisplayName("Refuses a tool window docking in another workbench, or of the identifier of another one")
    void refusesToolWindowsInConflict() {
        ToolWindow toolWindow = toolWindow("orders", ToolWindowAnchor.LEFT);
        new Workbench(false).getToolWindows().add(toolWindow);
        workbench.getToolWindows().add(toolWindow("records", ToolWindowAnchor.LEFT));

        assertThatIllegalArgumentException().isThrownBy(() -> workbench.getToolWindows().add(toolWindow));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> workbench.getToolWindows().add(toolWindow("records", ToolWindowAnchor.RIGHT)))
                .withMessageContaining("records");
        assertThat(workbench.getToolWindows()).hasSize(1);
    }

    @Test
    @DisplayName("Sorts its tool windows as a list does, each staying docked")
    void sortsToolWindows() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        ToolWindow customers = toolWindow("customers", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().addAll(orders, customers);
        scene();

        workbench.getToolWindows().sort(comparing(ToolWindow::getId));
        assertThat(workbench.getToolWindows()).containsExactly(customers, orders);
        assertThat(skin().getStripe(Side.LEFT).getButtons())
                .containsExactly(skin().getButton(customers), skin().getButton(orders));
        assertThat(orders.getWorkbench()).isSameAs(workbench);
    }

    @Test
    @DisplayName("Looks up a tool window by its identifier")
    void looksUpToolWindow() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().add(orders);

        assertThat(workbench.getToolWindow("orders")).isSameAs(orders);
        assertThat(workbench.getToolWindow("customers")).isNull();
    }

    @Test
    @DisplayName("Removes a tool window, its island, button, shortcuts and actions leaving the workbench")
    void removesToolWindow() {
        SimpleIntegerProperty refreshed = new SimpleIntegerProperty();
        Action refresh = action("orders.refresh", "Ctrl+R", () -> refreshed.set(refreshed.get() + 1));
        StackPane content = new StackPane();
        ToolWindow orders = ToolWindow.builder("orders", "Orders", Icons.RECORDS, content)
                .anchor(ToolWindowAnchor.BOTTOM).accelerator(keyCombination("Ctrl+1"))
                .actions(refresh).build();
        workbench.getToolWindows().add(orders);
        Scene scene = scene();

        assertThat(workbench.getToolWindows().remove(orders)).isTrue();
        assertThat(workbench.getToolWindow("orders")).isNull();
        assertThat(orders.getWorkbench()).isNull();
        assertThat(content.getScene()).isNull();
        assertThat(skin().getStripe(Side.LEFT).isVisible()).isFalse();
        pressControl(scene, KeyCode.R);
        pressControl(scene, KeyCode.DIGIT1);
        assertThat(refreshed.get()).isZero();
        assertThat(orders.isVisible()).isTrue();
        assertThat(workbench.getActionRegistry().searchEntries(null)).extracting(ActionSearch.Entry::action)
                .doesNotContain(orders.getToggleAction(), refresh);

        workbench.getToolWindows().add(orders);
        workbench.layout();
        assertThat(content.getScene()).isSameAs(scene);
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Moves a tool window to another side as the user does, the stripes following its order")
    void movesToolWindow() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        ToolWindow customers = toolWindow("customers", ToolWindowAnchor.LEFT);
        ToolWindow properties = toolWindow("properties", ToolWindowAnchor.RIGHT);
        workbench.getToolWindows().addAll(orders, customers, properties);
        scene();

        workbench.move(customers, ToolWindowAnchor.RIGHT, 0);
        assertThat(customers.getAnchor()).isEqualTo(ToolWindowAnchor.RIGHT);
        assertThat(workbench.getToolWindows()).containsExactly(orders, customers, properties);
        assertThat(skin().getStripe(Side.RIGHT).getButtons())
                .containsExactly(skin().getButton(customers), skin().getButton(properties));

        workbench.move(orders, ToolWindowAnchor.RIGHT, 5);
        assertThat(workbench.getToolWindows()).containsExactly(customers, properties, orders);
        assertThat(skin().getStripe(Side.LEFT).isVisible()).isFalse();

        workbench.move(properties, ToolWindowAnchor.BOTTOM, 0);
        assertThat(skin().getStripe(Side.LEFT).getButtons()).containsExactly(skin().getButton(properties));
        assertThat(orders.getWorkbench()).isSameAs(workbench);
    }

    @Test
    @DisplayName("Moves a tool window dropped on another stripe, its button unfired, both stripes showing meanwhile")
    void movesToolWindowDropped() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().add(orders);
        Scene scene = scene();
        ButtonBase button = skin().getButton(orders);
        Bounds start = button.localToScene(button.getLayoutBounds());

        mouse(button, MouseEvent.MOUSE_PRESSED, start.getCenterX(), start.getCenterY());
        mouse(button, MouseEvent.MOUSE_DRAGGED, start.getCenterX() + 40, start.getCenterY());
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isTrue();
        workbench.layout();
        Bounds right = skin().getStripe(Side.RIGHT).localToScene(skin().getStripe(Side.RIGHT).getLayoutBounds());
        mouse(button, MouseEvent.MOUSE_DRAGGED, right.getCenterX(), right.getMinY() + 10);
        assertThat(button.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("dragged"));
        assertThat(scene.lookup(".stripe-right .stripe-drop-marker").isVisible()).isTrue();
        mouse(button, MouseEvent.MOUSE_RELEASED, right.getCenterX(), right.getMinY() + 10);

        assertThat(orders.getAnchor()).isEqualTo(ToolWindowAnchor.RIGHT);
        assertThat(orders.isVisible()).isTrue();
        assertThat(button.isArmed()).isFalse();
        assertThat(button.getPseudoClassStates()).doesNotContain(PseudoClass.getPseudoClass("dragged"));
        assertThat(scene.lookup(".stripe-right .stripe-drop-marker").isVisible()).isFalse();
        assertThat(skin().getStripe(Side.RIGHT).getButtons()).containsExactly(button);

        mouse(button, MouseEvent.MOUSE_PRESSED, 0, 0);
        mouse(button, MouseEvent.MOUSE_RELEASED, 0, 0);
        assertThat(orders.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Ends a drag the mouse released out of reach at the next press, or once its tool window leaves")
    void endsDragsLeftOver() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        ToolWindow customers = toolWindow("customers", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().addAll(orders, customers);
        scene();
        ButtonBase button = skin().getButton(orders);
        Bounds start = button.localToScene(button.getLayoutBounds());

        mouse(button, MouseEvent.MOUSE_PRESSED, start.getCenterX(), start.getCenterY());
        mouse(button, MouseEvent.MOUSE_DRAGGED, start.getCenterX() + 40, start.getCenterY());
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isTrue();
        ButtonBase other = skin().getButton(customers);
        mouse(other, MouseEvent.MOUSE_PRESSED, 0, 0);
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isFalse();
        assertThat(button.getPseudoClassStates()).doesNotContain(PseudoClass.getPseudoClass("dragged"));

        mouse(other, MouseEvent.MOUSE_PRESSED, 0, 0);
        mouse(other, MouseEvent.MOUSE_DRAGGED, 40, 0);
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isTrue();
        workbench.getToolWindows().remove(customers);
        assertThat(skin().getStripe(Side.RIGHT).isVisible()).isFalse();
    }

    @Test
    @DisplayName("Drops a button at the bottom of the left stripe to dock its tool window under the content")
    void dropsAtBottomOfLeftStripe() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        ToolWindow log = toolWindow("log", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().addAll(orders, log);
        scene();
        ToolWindowStripe left = skin().getStripe(Side.LEFT);
        Bounds stripe = left.localToScene(left.getLayoutBounds());

        ToolWindowStripe.Target bottom = left.target(stripe.getCenterX(), stripe.getMaxY() - 2, skin().getButton(log));
        assertThat(bottom).isNotNull();
        assertThat(bottom.anchor()).isEqualTo(ToolWindowAnchor.BOTTOM);
        ToolWindowStripe.Target top = left.target(stripe.getCenterX(), stripe.getMinY() + 1, skin().getButton(log));
        assertThat(top.anchor()).isEqualTo(ToolWindowAnchor.LEFT);
        assertThat(top.index()).isZero();
        assertThat(left.target(stripe.getMaxX() + 50, stripe.getCenterY(), skin().getButton(log))).isNull();

        workbench.move(log, bottom.anchor(), bottom.index());
        assertThat(log.getAnchor()).isEqualTo(ToolWindowAnchor.BOTTOM);
    }

    @Test
    @DisplayName("Moves a tool window from the menu of its button, or hides it from there")
    void movesToolWindowFromMenu() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().add(orders);
        shown();
        ButtonBase button = skin().getButton(orders);

        button.fireEvent(new ContextMenuEvent(ContextMenuEvent.CONTEXT_MENU_REQUESTED, 0, 0, 100, 100, false, null));
        ContextMenu menu = (ContextMenu) Window.getWindows().stream().filter(ContextMenu.class::isInstance)
                .findFirst().orElseThrow();
        assertThat(menu.getItems()).extracting(MenuItem::getText)
                .containsExactly("Move to Left", "Move to Right", "Move to Bottom", null, "Hide");
        assertThat(menu.getItems().getFirst().isDisable()).isTrue();

        menu.getItems().get(1).fire();
        assertThat(orders.getAnchor()).isEqualTo(ToolWindowAnchor.RIGHT);
        menu.getItems().get(4).fire();
        assertThat(orders.isVisible()).isFalse();
        menu.hide();
    }

    @Test
    @DisplayName("Leaves the visibility and the side of a tool window the application binds to their binding")
    void leavesBoundToolWindowsToTheirBinding() {
        ListView<String> list = new ListView<>();
        Button editor = new Button("Editor");
        ToolWindow orders = ToolWindow.builder("orders", "Orders", Icons.RECORDS, list).build();
        ToolWindow customers = toolWindow("customers", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().addAll(orders, customers);
        workbench.setContent(new StackPane(editor));
        orders.visibleProperty().bind(new SimpleBooleanProperty(true));
        orders.anchorProperty().bind(new SimpleObjectProperty<>(ToolWindowAnchor.LEFT));
        Scene scene = shown();
        ToggleButton button = (ToggleButton) skin().getButton(orders);

        button.fire();
        orders.getHideAction().perform();
        list.requestFocus();
        list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, true, false, false, false));
        assertThat(orders.isVisible()).isTrue();
        assertThat(button.isSelected()).isTrue();
        assertThat(scene.getFocusOwner()).isSameAs(editor);

        workbench.move(orders, ToolWindowAnchor.RIGHT, 0);
        assertThat(orders.getAnchor()).isEqualTo(ToolWindowAnchor.LEFT);
        workbench.move(orders, ToolWindowAnchor.LEFT, 1);
        assertThat(workbench.getToolWindows()).containsExactly(customers, orders);

        button.fireEvent(new ContextMenuEvent(ContextMenuEvent.CONTEXT_MENU_REQUESTED, 0, 0, 100, 100, false, null));
        ContextMenu menu = (ContextMenu) Window.getWindows().stream().filter(ContextMenu.class::isInstance)
                .findFirst().orElseThrow();
        assertThat(menu.getItems()).extracting(MenuItem::isDisable).containsExactly(true, true, true, false, true);
        menu.hide();
    }

    @Test
    @DisplayName("Gives a tool window shown beside others on its side their size, so that the side keeps its size")
    void matchesSideOfToolWindowShown() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        ToolWindow customers = toolWindow("customers", ToolWindowAnchor.LEFT);
        ToolWindow log = toolWindow("log", ToolWindowAnchor.BOTTOM);
        ToolWindow problems = toolWindow("problems", ToolWindowAnchor.RIGHT);
        workbench.getToolWindows().addAll(orders, customers, log, problems);
        orders.setWidth(300);
        customers.setVisible(false);
        customers.setVisible(true);
        assertThat(customers.getWidth()).isEqualTo(300);

        log.setHeight(150);
        problems.setAnchor(ToolWindowAnchor.BOTTOM);
        assertThat(problems.getHeight()).isEqualTo(150);

        // A size the application binds is left to its binding, rather than failing in the listener matching it
        List<Throwable> failures = new ArrayList<>();
        Thread thread = Thread.currentThread();
        Thread.UncaughtExceptionHandler handler = thread.getUncaughtExceptionHandler();
        thread.setUncaughtExceptionHandler((failed, failure) -> failures.add(failure));
        try {
            customers.setVisible(false);
            customers.widthProperty().bind(new SimpleDoubleProperty(250));
            customers.setVisible(true);
        } finally {
            thread.setUncaughtExceptionHandler(handler);
        }
        assertThat(failures).isEmpty();
        assertThat(customers.getWidth()).isEqualTo(250);
    }

    @Test
    @DisplayName("Shows the tool windows docked at the bottom side by side, rather than one at a time")
    void showsBottomToolWindowsTogether() {
        ToolWindow log = toolWindow("log", ToolWindowAnchor.BOTTOM);
        ToolWindow problems = toolWindow("problems", ToolWindowAnchor.BOTTOM);
        workbench.getToolWindows().addAll(log, problems);
        scene();

        assertThat(log.isVisible()).isTrue();
        assertThat(problems.isVisible()).isTrue();
        assertThat(skin().getIslands().shown(ToolWindowAnchor.BOTTOM)).containsExactly(log, problems);
        assertThat(skin().getStripe(Side.LEFT).getButtons()).hasSize(2);
    }

    @Test
    @DisplayName("Shows the path to what the window shows as breadcrumbs, separated by chevrons")
    void showsPathAsBreadcrumbs() {
        StatusBar statusBar = workbench.getStatusBar();
        statusBar.getPath().setAll("Orders", "SO-10042");
        Label count = new Label("150 records");
        statusBar.getWidgets().add(count);
        scene();

        assertThat(statusBar.getStyleClass()).contains("status-bar");
        assertThat(statusBar.lookupAll(".breadcrumb")).extracting(node -> ((Label) node).getText())
                .containsExactly("Orders", "SO-10042");
        assertThat(statusBar.lookupAll(".breadcrumb-separator")).filteredOn(Node::isVisible).hasSize(1);
        assertThat(count.getParent().getStyleClass()).contains("status-widgets");

        statusBar.getPath().clear();
        assertThat(statusBar.lookupAll(".breadcrumb")).isEmpty();
        statusBar.setSkin(new StatusBarSkin(statusBar));
        assertThat(count.getParent().getStyleClass()).contains("status-widgets");
    }

    @Test
    @DisplayName("Holds the items of the main toolbar on its left, in its middle and on its right")
    void holdsToolbarItems() {
        MainToolbar toolbar = workbench.getMainToolbar();
        Node left = new Label("Left");
        Node center = new Label("Center");
        Node right = new Label("Right");
        toolbar.getLeftItems().add(left);
        toolbar.getCenterItems().add(center);
        toolbar.getRightItems().add(right);
        scene();

        assertThat(toolbar.getStyleClass()).contains("main-toolbar");
        assertThat(toolbar.getMinHeight()).isEqualTo(MainToolbar.HEIGHT);
        assertThat(toolbar.isFocusTraversable()).isFalse();
        assertThat(left.getParent().getStyleClass()).contains("toolbar-left");
        assertThat(center.getParent().getStyleClass()).contains("toolbar-center");
        assertThat(right.getParent().getStyleClass()).contains("toolbar-right");

        toolbar.setSkin(new MainToolbarSkin(toolbar));
        assertThat(left.getParent().getStyleClass()).contains("toolbar-left");
        assertThat(toolbar.lookupAll(".toolbar-left")).hasSize(1);
    }

    @Test
    @DisplayName("Clips the content of an island to its rounded corners")
    void clipsIslandContent() {
        StackPane content = new StackPane();
        Island island = new Island(content);
        new Scene(new StackPane(island));
        island.applyCss();
        island.resize(300, 200);

        assertThat(island.getSkin()).isInstanceOf(IslandSkin.class);
        assertThat(island.isFocusTraversable()).isFalse();
        assertThat(island.getContent()).isSameAs(content);
        assertThat(content.getParent()).isSameAs(island);
        assertThat(island.getClip().getLayoutBounds().getWidth()).isEqualTo(300);
        island.setContent(null);
        assertThat(island.getContent()).isNull();
        assertThat(content.getParent()).isNull();

        island.setContent(content);
        island.setSkin(new IslandSkin(island));
        assertThat(content.getParent()).isSameAs(island);
    }

    @Test
    @DisplayName("Opens its main menu from the first button of the main toolbar while it holds a menu")
    void opensMainMenuFromToolbar() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        MenuItem refresh = new MenuItem("Refresh");
        refresh.setAccelerator(keyCombination("Ctrl+R"));
        refresh.setOnAction(event -> refreshed.set(true));
        Menu file = new Menu("File");
        file.getItems().add(new Menu("Recent", null, refresh));
        workbench.getMainToolbar().getLeftItems().add(new TitleWidget("Record Explorer"));
        Scene scene = scene();
        HBox left = (HBox) workbench.getMainToolbar().lookup(".toolbar-left");
        assertThat(left.getChildren()).hasSize(1);

        workbench.getMainMenu().add(file);
        assertThat(workbench.hasSystemMenuBar()).isFalse();
        assertThat(stage.getStyle()).isEqualTo(StageStyle.EXTENDED);
        assertThat(stage.getScene()).isSameAs(scene);
        assertThat(workbench.getMainToolbar().getLeftItems()).hasSize(1);
        assertThat(left.getChildren().getFirst())
                .isInstanceOfSatisfying(ButtonBase.class,
                        button -> assertThat(button.getAccessibleText()).isEqualTo("Main Menu"));
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isTrue();

        // The button stays first, out of the items of the application, whatever they become
        workbench.getMainToolbar().getLeftItems().setAll(new TitleWidget("Order Desk"));
        assertThat(left.getChildren()).hasSize(2).first().isInstanceOf(ButtonBase.class);
        workbench.getMainMenu().clear();
        assertThat(left.getChildren()).hasSize(1);
    }

    @Test
    @DisplayName("Chooses the items of its main menu by their shortcuts as a menu bar does: validated, unless disabled")
    void choosesMenuItemsByShortcuts() {
        CheckMenuItem wrap = new CheckMenuItem("Word Wrap");
        wrap.setAccelerator(keyCombination("Ctrl+W"));
        SimpleBooleanProperty closed = new SimpleBooleanProperty();
        MenuItem close = new MenuItem("Close");
        close.setAccelerator(keyCombination("Ctrl+F4"));
        close.setDisable(true);
        close.setOnAction(event -> closed.set(true));
        workbench.getMainMenu().add(new Menu("View", null, wrap, close));
        Scene scene = scene();

        pressControl(scene, KeyCode.W);
        pressControl(scene, KeyCode.F4);
        assertThat(wrap.isSelected()).isTrue();
        assertThat(closed.get()).isFalse();

        close.setOnMenuValidation(event -> close.setDisable(false));
        pressControl(scene, KeyCode.F4);
        assertThat(closed.get()).isTrue();
    }

    @Test
    @DisplayName("Carries its main menu to the menu bar of the system, where it has one, leaving it the shortcuts")
    void carriesMainMenuToSystemMenuBar() {
        Workbench systemWorkbench = new Workbench(true);
        ToolWindow records = toolWindow("records", ToolWindowAnchor.LEFT);
        SimpleIntegerProperty toggled = new SimpleIntegerProperty();
        Action toggle = action("test.toggle", "Ctrl+1", () -> toggled.set(toggled.get() + 1));
        systemWorkbench.getToolWindows().add(records);
        systemWorkbench.getActionRegistry().getActions().add(toggle);
        Scene scene = systemWorkbench.createScene(stage);
        systemWorkbench.applyCss();
        systemWorkbench.getMainMenu().add(new Menu("View", null, ActionMenus.createItem(toggle)));

        assertThat(systemWorkbench.getChildrenUnmodifiable())
                .filteredOn(MenuBar.class::isInstance)
                .singleElement()
                .satisfies(menuBar -> {
                    assertThat(((MenuBar) menuBar).isUseSystemMenuBar()).isTrue();
                    assertThat(((MenuBar) menuBar).getMenus()).hasSize(1);
                    assertThat(menuBar.isManaged()).isFalse();
                });
        assertThat(systemWorkbench.getMainToolbar().menuButtonProperty().get()).isNull();
        assertThat(systemWorkbench.hasSystemMenuBar()).isTrue();
        pressControl(scene, KeyCode.DIGIT1);
        assertThat(toggled.get()).isZero();
    }

    @Test
    @DisplayName("Keeps its main menu in the main toolbar when told, whatever the operating system")
    void placesMainMenuInToolbar() {
        Workbench toolbarWorkbench = new Workbench(MainMenuPlacement.MAIN_TOOLBAR);
        toolbarWorkbench.getMainMenu().add(new Menu("File"));

        assertThat(toolbarWorkbench.hasSystemMenuBar()).isFalse();
        assertThat(toolbarWorkbench.getMainToolbar().menuButtonProperty().get()).isInstanceOf(ButtonBase.class);
        assertThat(toolbarWorkbench.getMainToolbar().getLeftItems()).isEmpty();
        assertThat(new Workbench(MainMenuPlacement.SYSTEM).hasSystemMenuBar())
                .isEqualTo(System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("mac"));
    }

    @Test
    @DisplayName("Titles the window with the initials of its title in a badge")
    void titlesWindowWithInitials() {
        assertThat(TitleWidget.initials("Record Explorer")).isEqualTo("RE");
        assertThat(TitleWidget.initials("Order Desk Viewer")).isEqualTo("OD");
        assertThat(TitleWidget.initials("explorer")).isEqualTo("EX");
        assertThat(TitleWidget.initials(" x ")).isEqualTo("X");
        assertThat(TitleWidget.initials("🚀 Launcher")).isEqualTo("🚀L");
        assertThat(TitleWidget.initials("🚀x")).isEqualTo("🚀X");
        assertThat(new TitleWidget("Record Explorer").getStyleClass()).contains("title-widget");

        TitleWidget widget = new TitleWidget();
        new Scene(new StackPane(widget));
        widget.applyCss();
        widget.setTitle("Order Desk");
        assertThat(widget.getSkin()).isInstanceOf(TitleWidgetSkin.class);
        assertThat(widget.isFocusTraversable()).isFalse();
        assertThat(((Label) widget.lookup(".title-badge")).getText()).isEqualTo("OD");
        assertThat(((Label) widget.lookup(".title-name")).getText()).isEqualTo("Order Desk");
        assertThat(widget.getTitle()).isEqualTo("Order Desk");
        widget.titleProperty().set(null);
        assertThat(widget.getTitle()).isEmpty();
        assertThat(widget.lookup(".title-badge").isVisible()).isFalse();
        widget.setTitle("Order Desk");

        widget.setSkin(new TitleWidgetSkin(widget));
        assertThat(widget.lookupAll(".title-name")).hasSize(1);

        // Its size is the one of what it shows, its padding added
        widget.setPadding(new Insets(0, 8, 0, 6));
        Node row = widget.getChildrenUnmodifiable().getFirst();
        assertThat(widget.prefWidth(-1)).isEqualTo(row.prefWidth(-1) + 14);
        assertThat(widget.minWidth(-1)).isEqualTo(row.minWidth(-1) + 14);
        assertThat(widget.prefHeight(-1)).isEqualTo(row.prefHeight(-1));
        assertThat(widget.minHeight(-1)).isEqualTo(row.minHeight(-1));
    }

    @Test
    @DisplayName("Performs the shortcuts of its tool windows and of the actions registered, out of any menu")
    void performsShortcutsOutOfMenus() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        ToolWindow records = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane())
                .accelerator(keyCombination("Ctrl+1"))
                .build();
        workbench.getToolWindows().add(records);
        Scene scene = scene();
        workbench.getActionRegistry().getActions().addAll(
                action("test.refresh", "Ctrl+R", () -> refreshed.set(true)),
                action("test.again", "Ctrl+R", () -> { }));

        pressControl(scene, KeyCode.DIGIT1);
        pressControl(scene, KeyCode.R);
        assertThat(records.isVisible()).isFalse();
        assertThat(refreshed.get()).isTrue();
    }

    @Test
    @DisplayName("Takes its shortcuts along to the scene it moves to")
    void movesShortcutsWithScene() {
        SimpleIntegerProperty refreshed = new SimpleIntegerProperty();
        workbench.getActionRegistry().getActions().add(action("test.refresh", "Ctrl+R",
                () -> refreshed.set(refreshed.get() + 1)));
        Scene first = workbench.createScene(stage);
        first.setRoot(new StackPane());
        Scene second = new Scene(workbench);

        pressControl(first, KeyCode.R);
        pressControl(second, KeyCode.R);
        assertThat(refreshed.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        ToolWindow orders = toolWindow("orders", ToolWindowAnchor.LEFT);
        workbench.getToolWindows().add(orders);
        workbench.setContent(new TextField());
        scene();
        workbench.setSkin(new WorkbenchSkin(workbench));
        workbench.applyCss();
        workbench.layout();

        assertThat(workbench.lookupAll(".stripe-button")).hasSize(1);
        assertThat(workbench.lookupAll(".main-toolbar")).hasSize(1);
        assertThat(workbench.lookupAll(".content-island")).hasSize(1);
        assertThat(skin().getStripe(Side.LEFT).getButtons()).hasSize(1);
        orders.getToggleAction().perform();
        assertThat(orders.isVisible()).isFalse();
        assertThat(List.copyOf(workbench.getChildrenUnmodifiable())).hasSize(3);
    }
}
