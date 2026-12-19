package com.chavaillaz.javafx.islands.workbench;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.Comparator.comparingInt;
import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.css.PseudoClass;
import javafx.event.EventType;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.Mnemonic;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionGroup;
import com.chavaillaz.javafx.islands.action.ActionMenus;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ShortcutEditor")
class ShortcutEditorTest {

    private static final PseudoClass RECORDING = PseudoClass.getPseudoClass("recording");
    private static final PseudoClass MODIFIED = PseudoClass.getPseudoClass("modified");
    private static final PseudoClass CONFLICT = PseudoClass.getPseudoClass("conflict");

    private final Stage stage = new Stage();
    private final SimpleIntegerProperty refreshed = new SimpleIntegerProperty();
    private final Action open = action("file.open", "Open", "Shortcut+O");
    private final Action save = action("file.save", "Save", "Shortcut+S");
    private final Action refresh = Action.builder("records.refresh", "Refresh").icon(Icons.REFRESH)
            .accelerator(keyCombination("Shortcut+R")).handler(() -> refreshed.set(refreshed.get() + 1)).build();
    private final Workbench workbench = new Workbench(false);

    ShortcutEditorTest() {
        workbench.getMainMenu().setAll(ActionMenus.createMenus(List.of(ActionGroup.of("File", open, save))));
        workbench.getActionRegistry().getActions().add(refresh);
    }

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    @Test
    @DisplayName("Lists the actions the window knows, with their menus and shortcuts")
    void listsKnownActions() {
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));

        assertThat(cells(editor).keySet())
                .containsExactly("Open", "Save", "Refresh", workbench.getSearchAction().getText());
        assertThat(label(cells(editor).get("Open"), ".shortcut-editor-path").getText()).isEqualTo("File");
        assertThat(label(cells(editor).get("Refresh"), ".shortcut-editor-path").getText()).isEmpty();
        assertThat(shortcut(editor, "Open").getText()).isEqualTo(keyCombination("Shortcut+O").getDisplayText());
        assertThat(button(editor).isDisable()).isTrue();

        workbench.getMainMenu().add(new Menu("View", null, ActionMenus.createItem(action("view.zoom", "Zoom", null))));
        editor.refresh();
        assertThat(cells(editor)).containsKey("Zoom");
    }

    @Test
    @DisplayName("Records the next shortcut pressed, leaving out lone modifiers and keys without one")
    void recordsShortcutPressed() {
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));
        ListView<?> list = list(editor);
        select(editor, "Refresh");

        press(list, KeyCode.ENTER);
        assertThat(cells(editor).get("Refresh").getPseudoClassStates()).contains(RECORDING);
        assertThat(shortcut(editor, "Refresh").getText()).isEqualTo(Texts.get("shortcuts.press"));
        press(list, KeyCode.SHIFT, true, false);
        press(list, KeyCode.K);
        press(list, KeyCode.K, true, false);
        assertThat(cells(editor).get("Refresh").getPseudoClassStates()).contains(RECORDING);
        press(list, KeyCode.K, true, true);
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination("Shortcut+Shift+K"));
        assertThat(cells(editor).get("Refresh").getPseudoClassStates()).doesNotContain(RECORDING);
        assertThat(shortcut(editor, "Refresh").getText())
                .isEqualTo(keyCombination("Shortcut+Shift+K").getDisplayText());
        assertThat(shortcut(editor, "Refresh").getPseudoClassStates()).contains(MODIFIED);
        assertThat(button(editor).isDisable()).isFalse();

        press(list, KeyCode.ENTER);
        press(list, KeyCode.ESCAPE);
        assertThat(cells(editor).get("Refresh").getPseudoClassStates()).doesNotContain(RECORDING);
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination("Shortcut+Shift+K"));

        // A function key needs no modifier
        press(list, KeyCode.ENTER);
        press(list, KeyCode.F6);
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination("F6"));

        // Choosing another action stops recording
        press(list, KeyCode.ENTER);
        select(editor, "Open");
        assertThat(cells(editor).get("Refresh").getPseudoClassStates()).doesNotContain(RECORDING);
    }

    @Test
    @DisplayName("Gives the shortcut a key stands for, the modifier of the platform named Shortcut")
    void readsShortcutOfKey() {
        assertThat(ShortcutEditor.shortcutOf(key(KeyCode.K, false, true))).isEqualTo(keyCombination("Shortcut+K"));
        assertThat(ShortcutEditor.shortcutOf(key(KeyCode.K, true, true)))
                .isEqualTo(keyCombination("Shortcut+Shift+K"));
        assertThat(ShortcutEditor.shortcutOf(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.K, false, false, true,
                false))).isEqualTo(keyCombination("Alt+K"));
        assertThat(ShortcutEditor.shortcutOf(key(KeyCode.F6, true, false))).isEqualTo(keyCombination("Shift+F6"));
        assertThat(ShortcutEditor.shortcutOf(key(KeyCode.K, true, false))).isNull();
        assertThat(ShortcutEditor.shortcutOf(key(KeyCode.CONTROL, false, true))).isNull();
    }

    @Test
    @DisplayName("Keeps the keys recorded from the shortcuts of the window")
    void keepsKeysFromWindow() {
        ShortcutEditor editor = new ShortcutEditor(workbench.getActionRegistry());
        workbench.setContent(editor);
        Scene scene = workbench.createScene(stage);
        stage.setWidth(800);
        stage.setHeight(500);
        stage.show();
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        ListView<?> list = list(editor);
        list.requestFocus();
        // The window looks the shortcut up among the actions registered before the one opening the search
        select(editor, workbench.getSearchAction().getText());

        press(list, KeyCode.ENTER);
        press(list, KeyCode.R, false, true);
        assertThat(workbench.getSearchAction().getAccelerator()).isEqualTo(keyCombination("Shortcut+R"));
        assertThat(refreshed.get()).isZero();
    }

    @Test
    @DisplayName("Keeps the keys recorded from the mnemonics of the window, until they are let go")
    void keepsKeysFromMnemonics() {
        ShortcutEditor editor = new ShortcutEditor(workbench.getActionRegistry());
        SimpleIntegerProperty saved = new SimpleIntegerProperty();
        Button saveButton = new Button("Save");
        saveButton.setOnAction(event -> saved.set(saved.get() + 1));
        show(new VBox(saveButton, editor));
        // The mnemonics take the meta key on macOS, and the alt key elsewhere
        boolean mac = System.getProperty("os.name").startsWith("Mac");
        KeyCode modifier = mac ? KeyCode.META : KeyCode.ALT;
        Scene scene = stage.getScene();
        scene.addMnemonic(new Mnemonic(saveButton, keyCombination(mac ? "Meta+S" : "Alt+S")));
        ListView<?> list = list(editor);
        select(editor, "Refresh");
        press(list, KeyCode.ENTER);
        List<String> seen = new ArrayList<>();
        scene.addEventFilter(KeyEvent.ANY, event -> seen.add(event.getEventType() + " " + event.getCode()));

        // The modifier let go alone, then the shortcut typed and repeated, the modifier repeated, and all let go
        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, modifier, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_RELEASED, modifier, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, modifier, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, KeyCode.S, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_TYPED, KeyCode.UNDEFINED, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, KeyCode.S, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_RELEASED, KeyCode.S, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, modifier, mac));
        list.fireEvent(mnemonic(KeyEvent.KEY_RELEASED, modifier, mac));
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination(mac ? "Shortcut+S" : "Alt+S"));
        assertThat(saved.get()).isZero();
        assertThat(seen).isEmpty();

        list.fireEvent(mnemonic(KeyEvent.KEY_PRESSED, KeyCode.S, mac));
        assertThat(saved.get()).isOne();
    }

    @Test
    @DisplayName("Removes a shortcut, gives back the one of an action or those of all")
    void removesAndResetsShortcuts() {
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));
        ListView<?> list = list(editor);
        select(editor, "Open");

        press(list, KeyCode.DELETE);
        assertThat(open.getAccelerator()).isNull();
        assertThat(shortcut(editor, "Open").getText()).isEmpty();
        assertThat(shortcut(editor, "Open").getPseudoClassStates()).contains(MODIFIED);

        // The items of the menu of an action: change, remove and reset its shortcut
        cells(editor).get("Open").getContextMenu().getItems().get(2).fire();
        assertThat(open.getAccelerator()).isEqualTo(keyCombination("Shortcut+O"));
        assertThat(shortcut(editor, "Open").getPseudoClassStates()).doesNotContain(MODIFIED);
        cells(editor).get("Save").getContextMenu().getItems().get(1).fire();
        assertThat(save.getAccelerator()).isNull();

        open.setAccelerator(keyCombination("Shortcut+Shift+O"));
        button(editor).fire();
        assertThat(open.getAccelerator()).isEqualTo(keyCombination("Shortcut+O"));
        assertThat(save.getAccelerator()).isEqualTo(keyCombination("Shortcut+S"));
        assertThat(button(editor).isDisable()).isTrue();
    }

    @Test
    @DisplayName("Marks the shortcut two actions share, naming the other one in its tooltip")
    void marksSharedShortcuts() {
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));

        refresh.setAccelerator(keyCombination("Shortcut+O"));
        assertThat(shortcut(editor, "Open").getPseudoClassStates()).contains(CONFLICT);
        assertThat(shortcut(editor, "Refresh").getPseudoClassStates()).contains(CONFLICT);
        assertThat(cells(editor).get("Refresh").getTooltip().getText())
                .isEqualTo(Texts.format("shortcuts.conflict", "Open"));
        assertThat(shortcut(editor, "Save").getPseudoClassStates()).doesNotContain(CONFLICT);

        refresh.setAccelerator(null);
        assertThat(shortcut(editor, "Open").getPseudoClassStates()).doesNotContain(CONFLICT);
        assertThat(cells(editor).get("Open").getTooltip()).isNull();
    }

    @Test
    @DisplayName("Filters the actions by the words of their text, menus or shortcut")
    void filtersActions() {
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));
        TextField filter = (TextField) editor.lookup(".shortcut-editor-filter");

        filter.setText("file");
        assertThat(cells(editor).keySet()).containsExactly("Open", "Save");
        filter.setText(keyCombination("Shortcut+R").getDisplayText());
        assertThat(cells(editor).keySet()).containsExactly("Refresh");
        filter.setText("shortcut+s");
        assertThat(cells(editor).keySet()).containsExactly("Save");
        filter.setText("nothing");
        assertThat(cells(editor)).isEmpty();
        filter.setText("");
        assertThat(cells(editor)).hasSize(4);
    }

    @Test
    @DisplayName("Leaves the shortcut of an action the application binds as it is")
    void leavesBoundShortcuts() {
        Action bound = action("records.bound", "Bound", null);
        bound.acceleratorProperty().bind(new SimpleObjectProperty<>(keyCombination("Shortcut+B")));
        workbench.getActionRegistry().getActions().add(bound);
        ShortcutEditor editor = show(new ShortcutEditor(workbench.getActionRegistry()));
        ListView<?> list = list(editor);
        select(editor, "Bound");

        assertThat(cells(editor).get("Bound").isDisable()).isTrue();
        press(list, KeyCode.ENTER);
        assertThat(cells(editor).get("Bound").getPseudoClassStates()).doesNotContain(RECORDING);
        press(list, KeyCode.DELETE);
        editor.resetAll();
        assertThat(bound.getAccelerator()).isEqualTo(keyCombination("Shortcut+B"));
    }

    @Test
    @DisplayName("Loads from FXML, given the registry of the window")
    void loadsFromFxml() throws IOException {
        FXMLLoader loader = new FXMLLoader();
        loader.getNamespace().put("workbench", workbench);
        ShortcutEditor editor = loader.load(new ByteArrayInputStream("""
                <?xml version="1.0" encoding="UTF-8"?>
                <?import com.chavaillaz.javafx.islands.workbench.ShortcutEditor?>
                <ShortcutEditor xmlns:fx="http://javafx.com/fxml" registry="$workbench.actionRegistry"/>
                """.getBytes(UTF_8)));

        assertThat(editor.getActions()).contains(open, save, refresh);
    }

    private <T extends Node> T show(T node) {
        stage.setScene(new Scene(new StackPane(node), 600, 400));
        stage.show();
        node.applyCss();
        stage.getScene().getRoot().layout();
        return node;
    }

    private static Action action(String id, String text, String accelerator) {
        Action.Builder builder = Action.builder(id, text).handler(() -> { });
        if (accelerator != null) {
            builder.accelerator(keyCombination(accelerator));
        }
        return builder.build();
    }

    private static ListView<?> list(ShortcutEditor editor) {
        return (ListView<?>) editor.lookup(".shortcut-editor-list");
    }

    private static Button button(ShortcutEditor editor) {
        return (Button) editor.lookup(".shortcut-editor-reset");
    }

    /**
     * Gives the cells showing an action, by the text of their action, in their order.
     */
    private static Map<String, ListCell<?>> cells(ShortcutEditor editor) {
        editor.applyCss();
        editor.layout();
        list(editor).layout();
        return editor.lookupAll(".shortcut-editor-cell").stream()
                .map(node -> (ListCell<?>) node)
                .filter(cell -> !cell.isEmpty() && cell.isVisible())
                .sorted(comparingInt(ListCell::getIndex))
                .collect(Collectors.toMap(cell -> ((Action) cell.getItem()).getText(), Function.identity(),
                        (first, second) -> first, LinkedHashMap::new));
    }

    private static Label shortcut(ShortcutEditor editor, String text) {
        return label(cells(editor).get(text), ".shortcut-editor-shortcut");
    }

    private static Label label(ListCell<?> cell, String selector) {
        return (Label) cell.lookup(selector);
    }

    @SuppressWarnings("unchecked")
    private static void select(ShortcutEditor editor, String text) {
        ListView<Action> list = (ListView<Action>) list(editor);
        list.getSelectionModel().select(list.getItems().stream()
                .filter(action -> action.getText().equals(text))
                .findFirst()
                .orElseThrow());
    }

    private static void press(Node target, KeyCode code) {
        press(target, code, false, false);
    }

    private static void press(Node target, KeyCode code, boolean shift, boolean shortcut) {
        target.fireEvent(key(code, shift, shortcut));
    }

    /**
     * Creates a key event of the letter S or of the modifier of the mnemonics, held until released: the meta key on
     * macOS, and the alt key elsewhere.
     */
    private static KeyEvent mnemonic(EventType<KeyEvent> type, KeyCode code, boolean mac) {
        String character = type == KeyEvent.KEY_TYPED ? "s" : KeyEvent.CHAR_UNDEFINED;
        boolean held = type != KeyEvent.KEY_RELEASED || !code.isModifierKey();
        return new KeyEvent(type, character, "", code, false, false, held && !mac, held && mac);
    }

    /**
     * Creates a key pressed, the modifier of the shortcuts of the platform down when told.
     */
    private static KeyEvent key(KeyCode code, boolean shift, boolean shortcut) {
        boolean metaShortcut = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.META, false, false, false, true)
                .isShortcutDown();
        return new KeyEvent(KeyEvent.KEY_PRESSED, "", "", code, shift, shortcut && !metaShortcut, false,
                shortcut && metaShortcut);
    }
}
