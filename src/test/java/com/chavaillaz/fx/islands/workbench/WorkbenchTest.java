package com.chavaillaz.fx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Locale;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.fx.islands.JavaFxExtension;
import com.chavaillaz.fx.islands.action.Action;
import com.chavaillaz.fx.islands.action.ActionMenus;
import com.chavaillaz.fx.islands.control.SearchField;
import com.chavaillaz.fx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Workbench")
class WorkbenchTest {

    private final Workbench workbench = new Workbench(false);
    private final BorderPane root = (BorderPane) ((StackPane) workbench.getNode()).getChildren().getFirst();

    private static Action action(String id, String accelerator, Runnable handler) {
        return Action.builder(id, id).accelerator(KeyCombination.keyCombination(accelerator)).handler(handler).build();
    }

    /**
     * Presses keys with the control key down where the focus stands, or else on the workbench.
     */
    private static void pressControl(Scene scene, KeyCode code) {
        Node target = scene.getFocusOwner() == null ? scene.getRoot() : scene.getFocusOwner();
        target.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, true, false, false));
    }

    @Test
    @DisplayName("Lays out the toolbar, the stripes, the islands and the status bar")
    void laysOutItsParts() {
        assertThat(workbench.getNode().getStyleClass()).contains("workbench");
        assertThat(root.getTop()).isSameAs(workbench.getMainToolbar().getNode());
        assertThat(root.getBottom()).isSameAs(workbench.getStatusBar().getNode());
        assertThat(root.getCenter()).isInstanceOf(IslandsPane.class);
        assertThat(root.getLeft().isVisible()).isFalse();
        assertThat(root.getRight().isVisible()).isFalse();
    }

    @Test
    @DisplayName("Shows the content in the island in the middle")
    void showsContentInMiddle() {
        StackPane content = new StackPane();
        workbench.setContent(content);

        assertThat(content.getParent()).isInstanceOfSatisfying(Island.class,
                island -> assertThat(island.getStyleClass()).contains("island", "content-island"));
    }

    @Test
    @DisplayName("Docks a tool window in an island headed by its title and actions, its button on the stripe")
    void docksToolWindow() {
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH).handler(() -> { }).build();
        StackPane content = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("records", "Orders", Icons.RECORDS, content)
                .actions(refresh)
                .build();
        workbench.addToolWindow(toolWindow);

        assertThat(workbench.getToolWindows()).containsExactly(toolWindow);
        assertThat(root.getLeft().isVisible()).isTrue();
        assertThat(root.getCenter().getPseudoClassStates()).contains(PseudoClass.getPseudoClass("left-stripe"));
        BorderPane layout = (BorderPane) content.getParent();
        HBox header = (HBox) layout.getTop();
        assertThat(header.getStyleClass()).contains("tool-window-header");
        assertThat(((Label) header.getChildren().getFirst()).getText()).isEqualTo("Orders");
        assertThat(header.getChildren()).filteredOn(ButtonBase.class::isInstance).hasSize(2);

        ((ButtonBase) header.getChildren().getLast()).fire();
        assertThat(toolWindow.isVisible()).isFalse();
        assertThat(layout.getParent().isManaged()).isFalse();
    }

    @Test
    @DisplayName("Follows the title and the actions of a tool window, their shortcuts included, as they change")
    void followsToolWindowChanges() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH)
                .accelerator(KeyCombination.keyCombination("Ctrl+R")).handler(() -> refreshed.set(true)).build();
        StackPane content = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("problems", "Problems", Icons.WARNING, content).build();
        workbench.addToolWindow(toolWindow);
        Scene scene = workbench.createScene(new Stage());
        HBox header = (HBox) ((BorderPane) content.getParent()).getTop();

        toolWindow.setTitle("Problems (3)");
        toolWindow.getActions().add(refresh);
        assertThat(((Label) header.getChildren().getFirst()).getText()).isEqualTo("Problems (3)");
        assertThat(((ToolWindowStripe) root.getLeft()).getButtons()).singleElement()
                .satisfies(button -> assertThat(((ButtonBase) button).getTooltip().getText()).startsWith("Problems (3)"));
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
    @DisplayName("Moves the focus into a tool window the user shows, and back to the content once hidden or removed")
    void movesFocusIntoToolWindow() {
        ListView<String> list = new ListView<>();
        Button editor = new Button("Editor");
        ToolWindow toolWindow = ToolWindow.builder("search", "Search", Icons.SEARCH, new VBox(new Label("Found"), list))
                .build();
        workbench.addToolWindow(toolWindow);
        toolWindow.setVisible(false);
        workbench.setContent(new StackPane(editor));
        Stage stage = new Stage();
        Scene scene = workbench.createScene(stage);
        stage.show();
        try {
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
            workbench.removeToolWindow(toolWindow);
            assertThat(scene.getFocusOwner()).isSameAs(editor);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Gives the focus back to the content on Escape in a tool window, which Shift+Escape hides as well")
    void escapesToContent() {
        ListView<String> list = new ListView<>();
        Button editor = new Button("Editor");
        ToolWindow toolWindow = ToolWindow.builder("search", "Search", Icons.SEARCH, list).build();
        workbench.addToolWindow(toolWindow);
        workbench.setContent(new StackPane(editor));
        Stage stage = new Stage();
        Scene scene = workbench.createScene(stage);
        stage.show();
        try {
            list.requestFocus();
            list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
            assertThat(scene.getFocusOwner()).isSameAs(editor);
            assertThat(toolWindow.isVisible()).isTrue();

            list.requestFocus();
            list.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, true, false, false, false));
            assertThat(scene.getFocusOwner()).isSameAs(editor);
            assertThat(toolWindow.isVisible()).isFalse();
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Leaves the escape key to a search field of a tool window clearing its text")
    void leavesEscapeToSearchField() {
        SearchField search = new SearchField();
        search.setText("SO-1004");
        Button editor = new Button("Editor");
        workbench.addToolWindow(ToolWindow.builder("search", "Search", Icons.SEARCH, new VBox(search)).build());
        workbench.setContent(new StackPane(editor));
        Stage stage = new Stage();
        Scene scene = workbench.createScene(stage);
        stage.show();
        try {
            search.requestFocus();
            search.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
            assertThat(search.getText()).isEmpty();
            assertThat(scene.getFocusOwner()).isSameAs(search);

            search.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));
            assertThat(scene.getFocusOwner()).isSameAs(editor);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Refuses a tool window docking in another workbench")
    void refusesToolWindowOfAnotherWorkbench() {
        ToolWindow toolWindow = ToolWindow.builder("orders", "Orders", Icons.RECORDS, new StackPane()).build();
        new Workbench(false).addToolWindow(toolWindow);

        assertThatIllegalArgumentException().isThrownBy(() -> workbench.addToolWindow(toolWindow));
    }

    @Test
    @DisplayName("Looks up a tool window by its identifier")
    void looksUpToolWindow() {
        ToolWindow orders = ToolWindow.builder("orders", "Orders", Icons.RECORDS, new StackPane()).build();
        workbench.addToolWindow(orders);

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
                .anchor(ToolWindowAnchor.BOTTOM).accelerator(KeyCombination.keyCombination("Ctrl+1"))
                .actions(refresh).build();
        workbench.addToolWindow(orders);
        Scene scene = workbench.createScene(new Stage());

        assertThat(workbench.removeToolWindow(orders)).isTrue();
        assertThat(workbench.getToolWindows()).isEmpty();
        assertThat(workbench.getToolWindow("orders")).isNull();
        assertThat(content.getScene()).isNull();
        assertThat(root.getLeft().isVisible()).isFalse();
        pressControl(scene, KeyCode.R);
        pressControl(scene, KeyCode.DIGIT1);
        assertThat(refreshed.get()).isZero();
        assertThat(orders.isVisible()).isTrue();
        assertThat(workbench.getActionRegistry().searchEntries(null)).extracting(ActionSearch.Entry::action)
                .doesNotContain(orders.getToggleAction(), refresh);
        assertThat(workbench.removeToolWindow(orders)).isFalse();

        workbench.addToolWindow(orders);
        assertThat(workbench.getToolWindows()).containsExactly(orders);
        assertThat(content.getScene()).isSameAs(scene);
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Docks a tool window on the right, its button on the stripe of the right")
    void docksToolWindowOnRight() {
        workbench.addToolWindow(ToolWindow.builder("structure", "Structure", Icons.OBJECT, new StackPane())
                .anchor(ToolWindowAnchor.RIGHT)
                .build());

        assertThat(root.getLeft().isVisible()).isFalse();
        assertThat(root.getRight().isVisible()).isTrue();
        assertThat(((ToolWindowStripe) root.getRight()).getButtons()).singleElement()
                .satisfies(button -> assertThat(button.getStyleClass()).contains("stripe-button"));
    }

    @Test
    @DisplayName("Refuses a second tool window of the same identifier")
    void refusesDuplicateToolWindow() {
        workbench.addToolWindow(ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build());
        ToolWindow duplicate = ToolWindow.builder("records", "Again", Icons.RECORDS, new StackPane()).build();

        assertThatIllegalArgumentException()
                .isThrownBy(() -> workbench.addToolWindow(duplicate))
                .withMessageContaining("records");
    }

    @Test
    @DisplayName("Shows the path to what the window shows as breadcrumbs")
    void showsPathAsBreadcrumbs() {
        StatusBar statusBar = workbench.getStatusBar();
        statusBar.getPath().setAll("Orders", "SO-10042");
        Label count = new Label("150 records");
        statusBar.getWidgets().add(count);

        HBox breadcrumbs = (HBox) ((HBox) statusBar.getNode()).getChildren().getFirst();
        assertThat(breadcrumbs.getChildren()).hasSize(3);
        assertThat(breadcrumbs.getChildren()).filteredOn(Label.class::isInstance)
                .extracting(node -> ((Label) node).getText())
                .containsExactly("Orders", "SO-10042");
        assertThat(count.getParent().getStyleClass()).contains("status-widgets");

        statusBar.getPath().clear();
        assertThat(breadcrumbs.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Holds the items of the main toolbar on its left and right")
    void holdsToolbarItems() {
        MainToolbar toolbar = workbench.getMainToolbar();
        Node left = new Label("Left");
        Node right = new Label("Right");
        toolbar.getLeftItems().add(left);
        toolbar.getRightItems().add(right);

        assertThat(toolbar.getNode().getStyleClass()).contains("main-toolbar");
        assertThat(toolbar.getNode().getMinHeight()).isEqualTo(MainToolbar.HEIGHT);
        assertThat(left.getParent().getStyleClass()).contains("toolbar-left");
        assertThat(right.getParent().getStyleClass()).contains("toolbar-right");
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
    @DisplayName("Opens its main menu from the first button of the main toolbar, its shortcuts working while closed")
    void opensMainMenuFromToolbar() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        MenuItem refresh = new MenuItem("Refresh");
        refresh.setAccelerator(KeyCombination.keyCombination("Ctrl+R"));
        refresh.setOnAction(event -> refreshed.set(true));
        Menu file = new Menu("File");
        file.getItems().add(new Menu("Recent", null, refresh));
        workbench.getMainToolbar().getLeftItems().add(new TitleWidget("Record Explorer"));
        workbench.setMainMenu(List.of(file));
        Stage stage = new Stage();
        Scene scene = workbench.createScene(stage);

        assertThat(workbench.hasSystemMenuBar()).isFalse();
        assertThat(stage.getStyle()).isEqualTo(StageStyle.EXTENDED);
        assertThat(stage.getScene()).isSameAs(scene);
        assertThat(workbench.getMainToolbar().getLeftItems().getFirst())
                .isInstanceOfSatisfying(ButtonBase.class,
                        button -> assertThat(button.getAccessibleText()).isEqualTo("Main Menu"));
        pressControl(scene, KeyCode.R);
        assertThat(refreshed.get()).isTrue();
    }

    @Test
    @DisplayName("Chooses the items of its main menu by their shortcuts as a menu bar does: validated, unless disabled")
    void choosesMenuItemsByShortcuts() {
        CheckMenuItem wrap = new CheckMenuItem("Word Wrap");
        wrap.setAccelerator(KeyCombination.keyCombination("Ctrl+W"));
        SimpleBooleanProperty closed = new SimpleBooleanProperty();
        MenuItem close = new MenuItem("Close");
        close.setAccelerator(KeyCombination.keyCombination("Ctrl+F4"));
        close.setDisable(true);
        close.setOnAction(event -> closed.set(true));
        workbench.setMainMenu(List.of(new Menu("View", null, wrap, close)));
        Scene scene = workbench.createScene(new Stage());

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
        ToolWindow records = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build();
        SimpleIntegerProperty toggled = new SimpleIntegerProperty();
        Action toggle = action("test.toggle", "Ctrl+1", () -> toggled.set(toggled.get() + 1));
        systemWorkbench.addToolWindow(records);
        systemWorkbench.getActionRegistry().getActions().add(toggle);
        Scene scene = systemWorkbench.createScene(new Stage());
        systemWorkbench.setMainMenu(List.of(new Menu("View", null, ActionMenus.createItem(toggle))));

        assertThat(((StackPane) systemWorkbench.getNode()).getChildren())
                .filteredOn(MenuBar.class::isInstance)
                .singleElement()
                .satisfies(menuBar -> {
                    assertThat(((MenuBar) menuBar).isUseSystemMenuBar()).isTrue();
                    assertThat(((MenuBar) menuBar).getMenus()).hasSize(1);
                    assertThat(menuBar.isManaged()).isFalse();
                });
        assertThat(systemWorkbench.getMainToolbar().getLeftItems()).isEmpty();
        assertThat(systemWorkbench.hasSystemMenuBar()).isTrue();
        pressControl(scene, KeyCode.DIGIT1);
        assertThat(toggled.get()).isZero();
    }

    @Test
    @DisplayName("Keeps its main menu in the main toolbar when told, whatever the operating system")
    void placesMainMenuInToolbar() {
        Workbench toolbarWorkbench = new Workbench(MainMenuPlacement.MAIN_TOOLBAR);
        toolbarWorkbench.setMainMenu(List.of(new Menu("File")));

        assertThat(toolbarWorkbench.hasSystemMenuBar()).isFalse();
        assertThat(toolbarWorkbench.getMainToolbar().getLeftItems()).singleElement().isInstanceOf(ButtonBase.class);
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
                .accelerator(KeyCombination.keyCombination("Ctrl+1"))
                .build();
        workbench.addToolWindow(records);
        Scene scene = workbench.createScene(new Stage());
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
        Scene first = workbench.createScene(new Stage());
        first.setRoot(new StackPane());
        Scene second = new Scene(workbench.getNode());

        pressControl(first, KeyCode.R);
        pressControl(second, KeyCode.R);
        assertThat(refreshed.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Docks a tool window under the content, its button at the bottom of the left stripe")
    void docksToolWindowAtBottom() {
        ToolWindow records = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build();
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, new StackPane())
                .anchor(ToolWindowAnchor.BOTTOM)
                .build();
        workbench.addToolWindow(records);
        workbench.addToolWindow(log);

        ToolWindowStripe stripe = (ToolWindowStripe) root.getLeft();
        assertThat(stripe.getButtons()).hasSize(2);
        assertThat(((VBox) stripe.getChildren().getLast()).getChildren()).containsExactly(stripe.getButtons().getLast());
        assertThat(log.getHeight()).isEqualTo(ToolWindow.DEFAULT_HEIGHT);
    }

    @Test
    @DisplayName("Shows one tool window at a time under the content")
    void showsOneToolWindowAtBottom() {
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, new StackPane())
                .anchor(ToolWindowAnchor.BOTTOM)
                .build();
        ToolWindow problems = ToolWindow.builder("problems", "Problems", Icons.WARNING, new StackPane())
                .anchor(ToolWindowAnchor.BOTTOM)
                .height(180)
                .build();
        workbench.addToolWindow(log);
        workbench.addToolWindow(problems);
        assertThat(log.isVisible()).isTrue();
        assertThat(problems.isVisible()).isFalse();

        problems.getToggleAction().perform();
        assertThat(problems.isVisible()).isTrue();
        assertThat(log.isVisible()).isFalse();
    }
}
