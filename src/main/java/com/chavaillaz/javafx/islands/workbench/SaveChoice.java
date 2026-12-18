package com.chavaillaz.javafx.islands.workbench;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * What the user chooses to do of the changes of editor tabs closing, alone or with their window.
 */
enum SaveChoice {

    /** Saves the changes, then closes. */
    SAVE,

    /** Closes, the changes lost. */
    DISCARD,

    /** Closes nothing. */
    CANCEL;

    /**
     * Asks the user in a dialog what to do of the changes, offering to save them when they can be.
     *
     * @param owner   the window the dialog stands over, or {@code null} for none
     * @param header  the question
     * @param content the text under the question
     * @param canSave whether the changes can be saved
     * @return the choice, {@link #CANCEL} when the dialog closes without one
     */
    static SaveChoice ask(@Nullable Window owner, String header, String content, boolean canSave) {
        ButtonType save = new ButtonType(Texts.get("tabs.save"), ButtonData.YES);
        ButtonType discard = new ButtonType(Texts.get("tabs.discard"), ButtonData.NO);
        ButtonType cancel = new ButtonType(Texts.get("cancel"), ButtonData.CANCEL_CLOSE);
        ButtonType[] choices = canSave ? new ButtonType[] {save, discard, cancel} : new ButtonType[] {discard, cancel};
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, content, choices);
        alert.setHeaderText(header);
        alert.initOwner(owner);
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isEmpty() || answer.get() == cancel) {
            return CANCEL;
        }
        return answer.get() == save ? SAVE : DISCARD;
    }
}
