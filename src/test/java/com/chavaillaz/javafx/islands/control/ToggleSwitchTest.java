package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ToggleSwitch")
class ToggleSwitchTest {

    private final ToggleSwitch toggleSwitch = new ToggleSwitch("Word Wrap");

    /**
     * Shows the switch in a scene, styled and laid out.
     */
    private ToggleSwitch laidOut() {
        new Scene(new StackPane(toggleSwitch), 300, 100);
        toggleSwitch.applyCss();
        toggleSwitch.resize(toggleSwitch.prefWidth(-1), toggleSwitch.prefHeight(-1));
        toggleSwitch.layout();
        return toggleSwitch;
    }

    private static void mouse(Node node, EventType<MouseEvent> type) {
        node.fireEvent(new MouseEvent(type, 0, 0, 0, 0, MouseButton.PRIMARY, 1, false, false, false, false,
                type == MouseEvent.MOUSE_PRESSED || type == MouseEvent.MOUSE_EXITED, false, false, false, false,
                true, null));
    }

    private static void key(Node node, EventType<KeyEvent> type) {
        node.fireEvent(new KeyEvent(type, "", "", KeyCode.SPACE, false, false, false, false));
    }

    @Test
    @DisplayName("Switches on a click and on the space key, as a toggle button does")
    void switchesOnClickAndSpace() {
        laidOut();
        assertThat(toggleSwitch.getStyleClass()).containsExactly("toggle-switch");
        assertThat(toggleSwitch.isSelected()).isFalse();

        mouse(toggleSwitch, MouseEvent.MOUSE_PRESSED);
        assertThat(toggleSwitch.isArmed()).isTrue();
        mouse(toggleSwitch, MouseEvent.MOUSE_RELEASED);
        assertThat(toggleSwitch.isSelected()).isTrue();

        key(toggleSwitch, KeyEvent.KEY_PRESSED);
        key(toggleSwitch, KeyEvent.KEY_RELEASED);
        assertThat(toggleSwitch.isSelected()).isFalse();
    }

    @Test
    @DisplayName("Stays as it was when the mouse leaves it before being released")
    void staysWhenReleasedElsewhere() {
        laidOut();
        for (EventType<MouseEvent> type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_EXITED,
                MouseEvent.MOUSE_RELEASED)) {
            mouse(toggleSwitch, type);
        }

        assertThat(toggleSwitch.isSelected()).isFalse();
        assertThat(toggleSwitch.isArmed()).isFalse();
    }

    @Test
    @DisplayName("Shows its text, then its track at its end, the thumb at the start of the track until on")
    void showsTrackAtEnd() {
        laidOut();
        Region track = (Region) toggleSwitch.lookup(".toggle-switch-track");
        Region thumb = (Region) toggleSwitch.lookup(".toggle-switch-thumb");
        double width = Math.ceil(toggleSwitch.prefWidth(-1)) + 100;
        toggleSwitch.resize(width, toggleSwitch.prefHeight(-1));
        toggleSwitch.layout();

        assertThat(toggleSwitch.getSkin()).isInstanceOf(ToggleSwitchSkin.class);
        assertThat(track.getBoundsInParent().getMaxX()).isEqualTo(width - toggleSwitch.snappedRightInset());
        assertThat(thumb.getTranslateX()).isZero();

        toggleSwitch.setSelected(true);
        toggleSwitch.layout();
        double room = track.getWidth() - track.snappedLeftInset() - track.snappedRightInset();
        assertThat(thumb.getTranslateX()).isEqualTo(room - thumb.getWidth());
        assertThat(thumb.getWidth()).isLessThan(room);
    }

    @Test
    @DisplayName("Leaves no gap after a text missing")
    void leavesNoGapWithoutText() {
        ToggleSwitch alone = new ToggleSwitch();
        new Scene(new StackPane(alone));
        alone.applyCss();
        Region track = (Region) alone.lookup(".toggle-switch-track");

        assertThat(alone.prefWidth(-1)).isEqualTo(alone.snappedLeftInset() + track.prefWidth(-1)
                + alone.snappedRightInset());
    }

    @Test
    @DisplayName("Arms again when the mouse comes back pressed, ignoring the other buttons and keys")
    void armsAgainWhenMouseComesBack() {
        laidOut();
        mouse(toggleSwitch, MouseEvent.MOUSE_PRESSED);
        mouse(toggleSwitch, MouseEvent.MOUSE_EXITED);
        assertThat(toggleSwitch.isArmed()).isFalse();
        toggleSwitch.fireEvent(new MouseEvent(MouseEvent.MOUSE_ENTERED, 0, 0, 0, 0, MouseButton.NONE, 0, false, false,
                false, false, true, false, false, false, false, true, null));
        assertThat(toggleSwitch.isArmed()).isTrue();
        mouse(toggleSwitch, MouseEvent.MOUSE_RELEASED);
        assertThat(toggleSwitch.isSelected()).isTrue();

        toggleSwitch.fireEvent(new MouseEvent(MouseEvent.MOUSE_PRESSED, 0, 0, 0, 0, MouseButton.SECONDARY, 1, false,
                false, false, false, false, false, true, false, false, true, null));
        toggleSwitch.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", KeyCode.ENTER, false, false, false, false));
        assertThat(toggleSwitch.isArmed()).isFalse();
        assertThat(toggleSwitch.isSelected()).isTrue();
    }

    @Test
    @DisplayName("Slides its thumb while its window shows, rather than moving it at once")
    void slidesThumbWhileShowing() {
        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(toggleSwitch), 300, 100));
        stage.show();
        try {
            toggleSwitch.applyCss();
            toggleSwitch.layout();
            Region thumb = (Region) toggleSwitch.lookup(".toggle-switch-thumb");
            toggleSwitch.requestFocus();
            toggleSwitch.setSelected(true);
            toggleSwitch.layout();

            assertThat(thumb.getTranslateX()).isZero();
            stage.getScene().getRoot().requestFocus();
            assertThat(toggleSwitch.isArmed()).isFalse();
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        laidOut();
        toggleSwitch.setSkin(new ToggleSwitchSkin(toggleSwitch));

        assertThat(toggleSwitch.lookupAll(".toggle-switch-track")).hasSize(1);
        mouse(toggleSwitch, MouseEvent.MOUSE_PRESSED);
        mouse(toggleSwitch, MouseEvent.MOUSE_RELEASED);
        assertThat(toggleSwitch.isSelected()).isTrue();
    }
}
