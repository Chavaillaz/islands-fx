package com.chavaillaz.javafx.islands.workbench;

import static java.util.stream.Collectors.groupingBy;
import static java.util.stream.Collectors.joining;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.collections.transformation.FilteredList;
import javafx.css.PseudoClass;
import javafx.event.EventHandler;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.control.SearchField;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.internal.FillingSkin;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The skin of a {@link ShortcutEditor}: its field and the button resetting the shortcuts in a row, above the list of
 * the actions. While recording a shortcut, it takes the keys of the window before its mnemonics and shortcuts do.
 */
final class ShortcutEditorSkin extends FillingSkin<ShortcutEditor> {

    /** The width of the list of the actions, in pixels, unless the application sizes the editor. */
    static final double LIST_WIDTH = 520;

    /** The height of the list of the actions, in pixels, unless the application sizes the editor. */
    static final double LIST_HEIGHT = 360;

    private static final PseudoClass RECORDING = PseudoClass.getPseudoClass("recording");
    private static final PseudoClass MODIFIED = PseudoClass.getPseudoClass("modified");
    private static final PseudoClass CONFLICT = PseudoClass.getPseudoClass("conflict");
    private static final Pattern SPACES = Pattern.compile("\\s+");

    private final SearchField filter = new SearchField();
    private final Button resetAll = new Button(Texts.get("shortcuts.resetAll"));
    private final FilteredList<Action> shown;
    private final ListView<Action> list = new ListView<>();
    private final VBox box;
    private final InvalidationListener onShortcutChanged = observable -> update();
    private final WeakInvalidationListener weakOnShortcutChanged = new WeakInvalidationListener(onShortcutChanged);
    private final List<Action> followed = new ArrayList<>();
    private final EventHandler<KeyEvent> onWindowKey = this::takeKey;
    private final Subscription subscriptions;
    private Map<String, List<Action>> sharing = Map.of();
    private @Nullable Action recording;
    private @Nullable Window keyWindow;
    private @Nullable KeyCode held;

    ShortcutEditorSkin(ShortcutEditor editor) {
        super(editor);
        filter.getStyleClass().add("shortcut-editor-filter");
        filter.setPromptText(Texts.get("shortcuts.filter"));
        resetAll.getStyleClass().add("shortcut-editor-reset");
        resetAll.setOnAction(event -> editor.resetAll());
        HBox.setHgrow(filter, Priority.ALWAYS);
        HBox bar = new HBox(8, filter, resetAll);
        bar.setAlignment(Pos.CENTER_LEFT);

        shown = new FilteredList<>(editor.getActions());
        list.setItems(shown);
        list.getStyleClass().add("shortcut-editor-list");
        list.setPlaceholder(new Label(Texts.get("search.none")));
        list.setCellFactory(view -> new ShortcutCell());
        list.setPrefSize(LIST_WIDTH, LIST_HEIGHT);
        list.addEventFilter(KeyEvent.KEY_PRESSED, this::onKeyPressed);
        VBox.setVgrow(list, Priority.ALWAYS);
        box = new VBox(8, bar, list);

        subscriptions = Subscription.combine(
                filter.textProperty().subscribe(text -> update()),
                // Recording stops once the user turns to something else
                list.focusedProperty().subscribe(focused -> {
                    if (!focused) {
                        stopRecording();
                    }
                }),
                list.getSelectionModel().selectedItemProperty().subscribe(selected -> {
                    if (selected != recording) {
                        stopRecording();
                    }
                }));
        follow();
        registerListChangeListener(editor.getActions(), change -> follow());
    }

    @Override
    public void install() {
        getChildren().setAll(box);
    }

    @Override
    protected Node node() {
        return box;
    }

    @Override
    public void dispose() {
        subscriptions.unsubscribe();
        giveKeysBack();
        followed.forEach(action -> action.acceleratorProperty().removeListener(weakOnShortcutChanged));
        followed.clear();
        getChildren().remove(box);
        super.dispose();
    }

    /**
     * Follows the shortcuts of the actions listed, which tell those shared and changed.
     */
    private void follow() {
        followed.forEach(action -> action.acceleratorProperty().removeListener(weakOnShortcutChanged));
        followed.clear();
        followed.addAll(getSkinnable().getActions());
        followed.forEach(action -> action.acceleratorProperty().addListener(weakOnShortcutChanged));
        update();
    }

    /**
     * Shows the actions matching the filter, their shortcuts as they stand.
     */
    private void update() {
        sharing = followed.stream()
                .filter(action -> action.getAccelerator() != null)
                .collect(groupingBy(action -> action.getAccelerator().getDisplayText()));
        shown.setPredicate(matching(filter.getText()));
        resetAll.setDisable(followed.stream().noneMatch(action -> ShortcutEditor.changeable(action)
                && ShortcutEditor.modified(action)));
        list.refresh();
    }

    /**
     * Gives what tells the actions holding every word of the filter in their text, menus or shortcut.
     */
    private Predicate<Action> matching(@Nullable String text) {
        String normalized = ActionSearch.normalize(text == null ? "" : text).strip();
        if (normalized.isEmpty()) {
            return action -> true;
        }
        String[] words = SPACES.split(normalized);
        return action -> {
            KeyCombination shortcut = action.getAccelerator();
            String searched = ActionSearch.normalize(action.getText() + ' ' + getSkinnable().path(action) + ' '
                    + (shortcut == null ? "" : shortcut.getDisplayText() + ' ' + shortcut.getName()));
            for (String word : words) {
                if (!searched.contains(word)) {
                    return false;
                }
            }
            return true;
        };
    }

    private void onKeyPressed(KeyEvent event) {
        Action selected = list.getSelectionModel().getSelectedItem();
        if (selected != null && event.getCode() == KeyCode.ENTER) {
            event.consume();
            record(selected);
        } else if (selected != null && (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE)) {
            event.consume();
            remove(selected);
        }
    }

    private void record(Action action) {
        if (!ShortcutEditor.changeable(action)) {
            return;
        }
        list.getSelectionModel().select(action);
        list.requestFocus();
        recording = action;
        takeKeys();
        list.refresh();
    }

    private void stopRecording() {
        giveKeysBack();
        if (recording != null) {
            recording = null;
            list.refresh();
        }
    }

    /**
     * Takes the keys of the window before its scene, which holds its mnemonics and shortcuts.
     */
    private void takeKeys() {
        giveKeysBack();
        Window window = list.getScene().getWindow();
        window.addEventFilter(KeyEvent.ANY, onWindowKey);
        keyWindow = window;
    }

    private void giveKeysBack() {
        if (keyWindow != null) {
            keyWindow.removeEventFilter(KeyEvent.ANY, onWindowKey);
            keyWindow = null;
        }
    }

    /**
     * Takes a key of the window while recording a shortcut, then the keys held once it is recorded, until they are let
     * go or another key is pressed.
     */
    private void takeKey(KeyEvent event) {
        Action recorded = recording;
        KeyCode code = event.getCode();
        boolean pressed = event.getEventType() == KeyEvent.KEY_PRESSED;
        if (recorded == null && pressed && !code.isModifierKey() && code != held) {
            giveKeysBack();
            return;
        }
        event.consume();
        if (recorded != null && pressed) {
            recordKey(recorded, event);
        } else if (recorded == null && event.getEventType() == KeyEvent.KEY_RELEASED) {
            if (code == held) {
                held = null;
            }
            if (held == null && !event.isShiftDown() && !event.isControlDown() && !event.isAltDown()
                    && !event.isMetaDown()) {
                giveKeysBack();
            }
        }
    }

    /**
     * Records the shortcut a key pressed stands for, or gives up on the escape key alone, ignoring the other keys.
     */
    private void recordKey(Action action, KeyEvent event) {
        KeyCombination shortcut = ShortcutEditor.shortcutOf(event);
        boolean escape = event.getCode() == KeyCode.ESCAPE && !event.isShortcutDown() && !event.isControlDown()
                && !event.isAltDown() && !event.isMetaDown() && !event.isShiftDown();
        if (shortcut != null || escape) {
            recording = null;
            held = event.getCode();
            list.refresh();
            if (shortcut != null) {
                action.setAccelerator(shortcut);
            }
        }
    }

    private static void remove(Action action) {
        if (ShortcutEditor.changeable(action)) {
            action.setAccelerator(null);
        }
    }

    private static void reset(Action action) {
        if (ShortcutEditor.changeable(action)) {
            action.setAccelerator(action.getDefaultAccelerator());
        }
    }

    /**
     * Gives the other actions of the shortcut of an action.
     */
    private List<Action> sharing(Action action) {
        KeyCombination shortcut = action.getAccelerator();
        return shortcut == null ? List.of() : sharing.getOrDefault(shortcut.getDisplayText(), List.of()).stream()
                .filter(other -> other != action)
                .toList();
    }

    /**
     * A cell showing an action: its icon, its text, its menus, and its shortcut, or what to do while recording it. Its
     * menu changes, removes or resets the shortcut, and a double click records it.
     */
    private final class ShortcutCell extends ListCell<Action> {

        private final IconView icon = new IconView();
        private final Label text = new Label();
        private final Label path = new Label();
        private final Label shortcut = new Label();
        private final HBox row;
        private final ContextMenu menu;

        private ShortcutCell() {
            getStyleClass().add("shortcut-editor-cell");
            text.setMnemonicParsing(false);
            text.setMinWidth(Region.USE_PREF_SIZE);
            path.getStyleClass().add("shortcut-editor-path");
            path.setMnemonicParsing(false);
            shortcut.getStyleClass().add("shortcut-editor-shortcut");
            shortcut.setMinWidth(Region.USE_PREF_SIZE);
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            row = new HBox(8, icon, text, path, spacer, shortcut);
            row.setAlignment(Pos.CENTER_LEFT);

            MenuItem change = item("shortcuts.change", ShortcutEditorSkin.this::record);
            MenuItem removing = item("shortcuts.remove", ShortcutEditorSkin::remove);
            MenuItem resetting = item("shortcuts.reset", ShortcutEditorSkin::reset);
            menu = new ContextMenu(change, removing, resetting);
            menu.setOnShowing(event -> {
                Action action = getItem();
                boolean fixed = action == null || !ShortcutEditor.changeable(action);
                change.setDisable(fixed);
                removing.setDisable(fixed || action.getAccelerator() == null);
                resetting.setDisable(fixed || !ShortcutEditor.modified(action));
            });
            setOnMouseClicked(event -> {
                if (!isEmpty() && event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                    record(getItem());
                }
            });
        }

        private MenuItem item(String key, Consumer<Action> handler) {
            MenuItem item = new MenuItem(Texts.get(key));
            item.setOnAction(event -> {
                Action action = getItem();
                if (action != null) {
                    handler.accept(action);
                }
            });
            return item;
        }

        @Override
        protected void updateItem(@Nullable Action action, boolean empty) {
            super.updateItem(action, empty);
            setText(null);
            boolean filled = !empty && action != null;
            boolean recorded = filled && action == recording;
            List<Action> others = filled ? sharing(action) : List.of();
            pseudoClassStateChanged(RECORDING, recorded);
            shortcut.pseudoClassStateChanged(MODIFIED, filled && ShortcutEditor.modified(action));
            shortcut.pseudoClassStateChanged(CONFLICT, !others.isEmpty());
            setTooltip(others.isEmpty() ? null : new Tooltip(Texts.format("shortcuts.conflict",
                    others.stream().map(Action::getText).collect(joining(", ")))));
            if (!filled) {
                setGraphic(null);
                setContextMenu(null);
                setAccessibleText(null);
                setDisable(false);
                return;
            }
            KeyCombination accelerator = action.getAccelerator();
            String keys = accelerator == null ? "" : accelerator.getDisplayText();
            icon.setIcon(action.getIcon());
            text.setText(action.getText());
            path.setText(getSkinnable().path(action));
            shortcut.setText(recorded ? Texts.get("shortcuts.press") : keys);
            setAccessibleText(keys.isEmpty() ? action.getText() : action.getText() + ", " + keys);
            setDisable(!ShortcutEditor.changeable(action));
            setContextMenu(menu);
            setGraphic(row);
        }
    }
}
