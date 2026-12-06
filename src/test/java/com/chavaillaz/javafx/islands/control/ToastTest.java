package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;
import static org.assertj.core.api.Assertions.offset;

import java.util.ArrayList;
import java.util.List;
import javafx.animation.PauseTransition;
import javafx.css.PseudoClass;
import javafx.event.ActionEvent;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Toast")
class ToastTest {

    private final Stage stage = new Stage();

    ToastTest() {
        stage.setScene(new Scene(new StackPane(), 600, 400));
        stage.setX(100);
        stage.setY(50);
        stage.show();
    }

    @AfterEach
    void hideWindow() {
        stage.hide();
    }

    private static Bounds shown(Toast toast) {
        toast.getScene().getRoot().layout();
        Node content = toast.getSkin().getNode();
        return content.localToScreen(content.getLayoutBounds());
    }

    private static void end(Toast toast) {
        PauseTransition timer = toast.getTimer();
        assertThat(timer).isNotNull();
        timer.getOnFinished().handle(new ActionEvent());
    }

    @Test
    @DisplayName("Shows its text beside the icon of its tone, centered over the bottom of its window")
    void showsCenteredOverBottom() {
        Toast toast = Toast.show(stage, "Copied to the clipboard", Tone.SUCCESS);

        assertThat(toast.isShowing()).isTrue();
        Node root = toast.getSkin().getNode();
        assertThat(root.getStyleClass()).contains("toast");
        assertThat(root.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("success"));
        assertThat(((Label) root.lookup(".toast-text")).getText()).isEqualTo("Copied to the clipboard");
        assertThat(((IconView) root.lookup(".toast-icon")).getIcon()).isEqualTo(Icons.SUCCESS);
        Bounds shown = shown(toast);
        assertThat(shown.getCenterX()).isCloseTo(stage.getX() + stage.getWidth() / 2, offset(1.0));
        assertThat(shown.getMaxY()).isCloseTo(stage.getY() + stage.getHeight() - Toast.MARGIN, offset(1.0));
        toast.hide();
    }

    @Test
    @DisplayName("Keeps its gap over the bottom of its window when its text wraps")
    void keepsGapWhenTextWraps() {
        double oneLine = shown(Toast.show(stage, "Copied", Tone.NEUTRAL)).getHeight();

        Toast toast = Toast.show(stage, "The export of the selected orders failed, the shared folder being out of "
                + "reach. Check the network and the rights on the folder, then try again.", Tone.DANGER);

        Bounds shown = shown(toast);
        assertThat(shown.getHeight()).isGreaterThan(oneLine);
        assertThat(shown.getMaxY()).isCloseTo(stage.getY() + stage.getHeight() - Toast.MARGIN, offset(1.0));
        toast.hide();
    }

    @Test
    @DisplayName("Follows its text and tone while showing")
    void followsTextAndTone() {
        Toast toast = Toast.show(stage, "Saving", Tone.INFO);

        toast.setText("Could not save");
        toast.setTone(Tone.DANGER);

        Node root = toast.getSkin().getNode();
        assertThat(((Label) root.lookup(".toast-text")).getText()).isEqualTo("Could not save");
        assertThat(root.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("danger"))
                .doesNotContain(PseudoClass.getPseudoClass("info"));
        assertThat(((IconView) root.lookup(".toast-icon")).getIcon()).isEqualTo(Icons.ERROR);
        toast.toneProperty().set(null);
        assertThat(toast.getTone()).isEqualTo(Tone.NEUTRAL);
        toast.hide();
    }

    @Test
    @DisplayName("Hides once its duration is over, or once clicked")
    void hidesAfterDurationOrClick() {
        Toast toast = Toast.show(stage, "Copied", Tone.NEUTRAL);
        assertThat(toast.getTimer().getDuration()).isEqualTo(Toast.DEFAULT_DURATION);
        end(toast);
        assertThat(toast.isShowing()).isFalse();

        Toast clicked = Toast.show(stage, "Copied", Tone.NEUTRAL);
        clicked.getSkin().getNode().fireEvent(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0,
                MouseButton.PRIMARY, 1, false, false, false, false, true, false, false, false, false, false, null));
        assertThat(clicked.isShowing()).isFalse();
    }

    @Test
    @DisplayName("Stays until clicked when its duration is indefinite")
    void staysWhenIndefinite() {
        Toast toast = new Toast("Offline", Tone.WARNING);
        toast.setDuration(Duration.INDEFINITE);
        toast.show(stage);

        assertThat(toast.getTimer()).isNull();
        assertThat(toast.isShowing()).isTrue();
        toast.hide();
    }

    @Test
    @DisplayName("Refuses a duration negative or unknown, which its property counts as the default one")
    void refusesNegativeDuration() {
        Toast toast = new Toast("Copied", Tone.NEUTRAL);

        assertThatIllegalArgumentException().isThrownBy(() -> toast.setDuration(Duration.seconds(-1)));
        assertThatIllegalArgumentException().isThrownBy(() -> toast.setDuration(Duration.UNKNOWN));
        toast.durationProperty().set(Duration.seconds(-1));
        toast.show(stage);

        assertThat(toast.getTimer().getDuration()).isEqualTo(Toast.DEFAULT_DURATION);
        toast.hide();
    }

    @Test
    @DisplayName("Replaces the toast its window showed, and hides along with its window")
    void replacesFormerToast() {
        Toast first = Toast.show(stage, "First", Tone.NEUTRAL);
        Toast second = Toast.show(stage, "Second", Tone.NEUTRAL);

        assertThat(first.isShowing()).isFalse();
        assertThat(second.isShowing()).isTrue();
        assertThat(stage.getProperties()).containsEntry(Toast.class, second);

        stage.hide();
        assertThat(second.isShowing()).isFalse();
        assertThat(stage.getProperties()).doesNotContainKey(Toast.class);
    }

    @Test
    @DisplayName("Leaves the Escape key to its window")
    void leavesEscapeToWindow() {
        List<KeyCode> pressed = new ArrayList<>();
        Node root = stage.getScene().getRoot();
        root.addEventHandler(KeyEvent.KEY_PRESSED, event -> pressed.add(event.getCode()));
        Toast toast = Toast.show(stage, "Copied", Tone.NEUTRAL);

        root.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ESCAPE, false, false, false, false));

        assertThat(pressed).containsExactly(KeyCode.ESCAPE);
        assertThat(toast.isShowing()).isTrue();
        toast.hide();
    }

    @Test
    @DisplayName("Moves to another window, the former one letting it go")
    void movesToAnotherWindow() {
        Stage other = new Stage();
        other.setScene(new Scene(new StackPane(), 300, 200));
        other.show();
        try {
            Toast toast = Toast.show(stage, "Copied", Tone.NEUTRAL);

            toast.show(other);

            assertThat(toast.isShowing()).isTrue();
            assertThat(toast.getOwnerWindow()).isSameAs(other);
            assertThat(stage.getProperties()).doesNotContainKey(Toast.class);
            assertThat(other.getProperties()).containsEntry(Toast.class, toast);
        } finally {
            other.hide();
        }
    }

    @Test
    @DisplayName("Takes the stylesheets of its window, as a menu does")
    void takesStylesheetsOfWindow() {
        stage.getScene().getStylesheets().add("feature.css");

        Toast toast = Toast.show(stage, "Copied", Tone.NEUTRAL);

        assertThat(toast.getScene().getStylesheets()).containsExactly("feature.css");
        toast.hide();
    }

    @Test
    @DisplayName("Refuses a window not showing")
    void refusesWindowNotShowing() {
        stage.hide();

        assertThatIllegalStateException().isThrownBy(() -> Toast.show(stage, "Copied", Tone.NEUTRAL));
    }
}
