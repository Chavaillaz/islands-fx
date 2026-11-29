package com.chavaillaz.javafx.islands.workbench;

import static java.util.Comparator.comparing;
import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionMenus;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ActionRegistry")
class ActionRegistryTest {

    private final Workbench workbench = new Workbench(false);
    private final ActionRegistry registry = workbench.getActionRegistry();
    private final SimpleStringProperty performed = new SimpleStringProperty("");
    private final Stage stage = new Stage();

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    private Scene shown() {
        Scene scene = workbench.createScene(stage);
        stage.setWidth(900);
        stage.setHeight(600);
        stage.show();
        workbench.applyCss();
        workbench.layout();
        return scene;
    }

    private Action action(String id, String accelerator) {
        return Action.builder(id, id).accelerator(keyCombination(accelerator))
                .handler(() -> performed.set(id)).build();
    }

    private static void pressControl(Scene scene, KeyCode code) {
        Node target = scene.getFocusOwner() == null ? scene.getRoot() : scene.getFocusOwner();
        target.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, false, true, false, false));
    }

    @Test
    @DisplayName("Performs the action of a shortcut in the part of the window holding the focus first, the innermost")
    void performsShortcutsOfFocusFirst() {
        TextField first = new TextField();
        TextField second = new TextField();
        HBox editors = new HBox(first, second);
        ActionRegistry.getContextActions(first).add(action("first.save", "Ctrl+S"));
        ActionRegistry.getContextActions(editors).addAll(action("editors.save", "Ctrl+S"),
                action("editors.format", "Ctrl+L"));
        registry.getActions().add(action("window.save", "Ctrl+S"));
        workbench.setContent(new StackPane(editors));
        TextField elsewhere = new TextField();
        workbench.getMainToolbar().getRightItems().add(elsewhere);
        Scene scene = shown();

        first.requestFocus();
        pressControl(scene, KeyCode.S);
        assertThat(performed.get()).isEqualTo("first.save");
        second.requestFocus();
        pressControl(scene, KeyCode.S);
        assertThat(performed.get()).isEqualTo("editors.save");
        pressControl(scene, KeyCode.L);
        assertThat(performed.get()).isEqualTo("editors.format");
        elsewhere.requestFocus();
        pressControl(scene, KeyCode.S);
        assertThat(performed.get()).isEqualTo("window.save");
        performed.set("");
        pressControl(scene, KeyCode.L);
        assertThat(performed.get()).isEmpty();
    }

    @Test
    @DisplayName("Gives an action by its identifier, in the part of the window holding the focus first")
    void givesActionById() {
        TextField editor = new TextField();
        Action format = action("editor.format", "Ctrl+L");
        ActionRegistry.getContextActions(editor).add(format);
        Action refresh = action("records.refresh", "Ctrl+R");
        registry.getActions().add(refresh);
        ToolWindow records = ToolWindow.builder("records", "Records", Icons.RECORDS, new StackPane()).build();
        workbench.getToolWindows().add(records);
        workbench.setContent(editor);
        shown();

        assertThat(registry.getAction("records.refresh")).isSameAs(refresh);
        assertThat(registry.getAction("records.toggle")).isSameAs(records.getToggleAction());
        assertThat(registry.getAction("workbench.searchActions")).isSameAs(workbench.getSearchAction());
        assertThat(registry.getAction("editor.format")).isNull();
        editor.requestFocus();
        assertThat(registry.getAction("editor.format")).isSameAs(format);
        assertThat(registry.getAction("records.missing")).isNull();
    }

    @Test
    @DisplayName("Knows the actions of its main menu, those registered and those of its tool windows, each once")
    void knowsActionsOfWindow() {
        Action refresh = action("records.refresh", "Ctrl+R");
        Action export = action("records.export", "Ctrl+E");
        ToolWindow records = ToolWindow.builder("records", "Records", Icons.RECORDS, new StackPane())
                .actions(refresh).build();
        workbench.getToolWindows().add(records);
        registry.getActions().add(export);
        workbench.getMainMenu().add(new Menu("File", null, ActionMenus.createItem(refresh), new MenuItem("Quit")));

        assertThat(registry.getKnownActions()).extracting(Action::getId).containsExactly("records.refresh",
                "menu.File.Quit", "records.export", "records.toggle", "workbench.searchActions");
    }

    @Test
    @DisplayName("Refuses an action registered already, or of the identifier of another action of the window")
    void refusesActionsInConflict() {
        Action refresh = action("records.refresh", "Ctrl+R");
        registry.getActions().add(refresh);
        workbench.getToolWindows().add(ToolWindow.builder("records", "Records", Icons.RECORDS, new StackPane())
                .build());

        assertThatIllegalArgumentException().isThrownBy(() -> registry.getActions().add(refresh));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> registry.getActions().add(action("records.refresh", "Ctrl+F5")))
                .withMessageContaining("records.refresh");
        assertThatIllegalArgumentException()
                .isThrownBy(() -> registry.getActions().add(action("records.toggle", "Ctrl+1")));
        registry.getActions().set(0, action("records.refresh", "F5"));
        assertThat(registry.getActions()).singleElement()
                .satisfies(action -> assertThat(action).isNotSameAs(refresh));
        registry.getActions().clear();
        assertThat(registry.getActions()).isEmpty();
    }

    @Test
    @DisplayName("Sorts the actions registered as a list does")
    void sortsActionsRegistered() {
        Action refresh = action("records.refresh", "Ctrl+R");
        Action export = action("records.export", "Ctrl+E");
        registry.getActions().addAll(refresh, export);

        registry.getActions().sort(comparing(Action::getId));
        assertThat(registry.getActions()).containsExactly(export, refresh);
    }

    @Test
    @DisplayName("Performs an action under the shortcut the user gave it at once")
    void followsShortcutsChanged() {
        Action refresh = action("records.refresh", "Ctrl+R");
        registry.getActions().add(refresh);
        Scene scene = shown();

        refresh.setAccelerator(keyCombination("Ctrl+U"));
        pressControl(scene, KeyCode.R);
        assertThat(performed.get()).isEmpty();
        pressControl(scene, KeyCode.U);
        assertThat(performed.get()).isEqualTo("records.refresh");
        assertThat(refresh.getDefaultAccelerator()).isEqualTo(keyCombination("Ctrl+R"));
    }

    @Test
    @DisplayName("Changes the shortcut of an item of the main menu the application made through the action of the item")
    void changesShortcutsOfMenuItems() {
        CheckMenuItem wrap = new CheckMenuItem("Word Wrap");
        wrap.setAccelerator(keyCombination("Ctrl+W"));
        workbench.getMainMenu().add(new Menu("View", null, wrap));
        Scene scene = shown();
        Action action = registry.getAction("menu.View.Word Wrap");

        action.setAccelerator(keyCombination("Ctrl+J"));
        assertThat(wrap.getAccelerator()).isEqualTo(keyCombination("Ctrl+J"));
        assertThat(action.getDefaultAccelerator()).isEqualTo(keyCombination("Ctrl+W"));
        pressControl(scene, KeyCode.W);
        assertThat(wrap.isSelected()).isFalse();
        pressControl(scene, KeyCode.J);
        assertThat(wrap.isSelected()).isTrue();

        wrap.setAccelerator(keyCombination("Ctrl+K"));
        assertThat(action.getAccelerator()).isEqualTo(keyCombination("Ctrl+K"));
    }

    @Test
    @DisplayName("Keeps the actions of a part of the window in its node, empty until given")
    void keepsContextActionsInNode() {
        StackPane part = new StackPane();
        assertThat(ActionRegistry.getContextActions(part)).isEmpty();
        Action format = action("editor.format", "Ctrl+L");
        ActionRegistry.getContextActions(part).add(format);

        assertThat(ActionRegistry.getContextActions(part)).containsExactly(format);
    }
}
