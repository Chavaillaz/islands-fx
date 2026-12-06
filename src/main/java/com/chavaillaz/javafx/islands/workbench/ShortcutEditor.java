package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static javafx.collections.FXCollections.observableArrayList;
import static javafx.collections.FXCollections.unmodifiableObservableList;

import java.util.Map;
import java.util.Objects;
import javafx.beans.NamedArg;
import javafx.collections.ObservableList;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyCombination.ModifierValue;
import javafx.scene.input.KeyEvent;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;

/**
 * Lets the user change the shortcuts of the actions a window knows: the list of the actions, with their menus and
 * shortcuts, under a field filtering them by their text or shortcut. A shortcut the user changed stands out, and one
 * that two actions share is marked, its tooltip naming the other actions.
 * <p>
 * A double click on an action, or the enter key, records the next shortcut pressed for it, which the escape key gives
 * up, and the delete key removes its shortcut. The menu of an action changes, removes or resets its shortcut, and a
 * button resets them all. A shortcut needs a modifier other than shift, unless it is a function key. The state of the
 * window keeps the shortcuts changed. The shortcut of an action the application binds stays as it is.
 * <p>
 * It carries the style class {@code shortcut-editor}, its field {@code shortcut-editor-filter}, its button
 * {@code shortcut-editor-reset} and its list {@code shortcut-editor-list}. An action listed carries
 * {@code shortcut-editor-cell}, and {@code :recording} while recording its shortcut; its menus
 * {@code shortcut-editor-path}, and its shortcut {@code shortcut-editor-shortcut}, with {@code :modified} once changed
 * and {@code :conflict} when another action has it. An FXML file declares it as
 * {@code <ShortcutEditor registry="$workbench.actionRegistry"/>}.
 */
public final class ShortcutEditor extends Control {

    private final ActionRegistry registry;
    private final ObservableList<Action> actions = observableArrayList();
    private final ObservableList<Action> listed = unmodifiableObservableList(actions);
    private Map<Action, String> paths = Map.of();

    /**
     * Creates an editor listing the actions a registry knows.
     *
     * @param registry the registry, such as the one of the workbench
     */
    public ShortcutEditor(@NamedArg("registry") ActionRegistry registry) {
        this.registry = requireNonNull(registry, "registry");
        getStyleClass().add("shortcut-editor");
        refresh();
    }

    /**
     * Lists the actions the registry knows again, such as once the main menu changed.
     */
    public void refresh() {
        paths = registry.menuPaths();
        actions.setAll(registry.getKnownActions());
    }

    /**
     * Gives back to every action listed the shortcut it was built with.
     */
    public void resetAll() {
        actions.stream()
                .filter(ShortcutEditor::changeable)
                .forEach(action -> action.setAccelerator(action.getDefaultAccelerator()));
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new ShortcutEditorSkin(this);
    }

    /**
     * Gives the actions listed, those the registry knew when last refreshed.
     */
    ObservableList<Action> getActions() {
        return listed;
    }

    /**
     * Gives the path of the menus holding an action, empty for one out of the main menu.
     */
    String path(Action action) {
        return paths.getOrDefault(action, "");
    }

    /**
     * Tells whether the user can change the shortcut of an action, one the application does not bind.
     */
    static boolean changeable(Action action) {
        return !action.acceleratorProperty().isBound();
    }

    /**
     * Tells whether the shortcut of an action is not the one it was built with.
     */
    static boolean modified(Action action) {
        return !Objects.equals(action.getAccelerator(), action.getDefaultAccelerator());
    }

    /**
     * Gives the shortcut a key pressed stands for: a key with a modifier other than shift, or a function key, the
     * modifier of the shortcuts of the platform named {@code Shortcut}, so that it works on the others as well.
     *
     * @param event the key pressed
     * @return the shortcut, or {@code null} for a key that cannot be one
     */
    static @Nullable KeyCombination shortcutOf(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code.isModifierKey() || code == KeyCode.UNDEFINED) {
            return null;
        }
        // The modifier of the shortcuts is the meta key on macOS, and the control key elsewhere
        boolean metaShortcut = new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.META, false, false, false, true)
                .isShortcutDown();
        boolean shortcut = event.isShortcutDown();
        boolean control = event.isControlDown() && (metaShortcut || !shortcut);
        boolean meta = event.isMetaDown() && (!metaShortcut || !shortcut);
        if (!shortcut && !control && !meta && !event.isAltDown() && !code.isFunctionKey()) {
            return null;
        }
        return new KeyCodeCombination(code, down(event.isShiftDown()), down(control), down(event.isAltDown()),
                down(meta), down(shortcut));
    }

    private static ModifierValue down(boolean down) {
        return down ? ModifierValue.DOWN : ModifierValue.UP;
    }
}
