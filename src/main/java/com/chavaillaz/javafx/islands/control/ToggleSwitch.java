package com.chavaillaz.javafx.islands.control;

import javafx.beans.NamedArg;
import javafx.scene.control.Skin;
import javafx.scene.control.ToggleButton;

/**
 * A switch turning something on or off, as a check box does: its text, if any, then its track, along which its thumb
 * slides to the end once on.
 * <p>
 * It is a toggle button, selected while on, which a click or the space key switches. It carries the style class
 * {@code toggle-switch}, its track {@code toggle-switch-track} and its thumb {@code toggle-switch-thumb}, the track
 * standing at the end of the switch when it is wider than its text needs. An FXML file declares it as
 * {@code <ToggleSwitch text="Word Wrap" selected="true"/>}.
 */
public final class ToggleSwitch extends ToggleButton {

    /**
     * Creates a switch without text, off.
     */
    public ToggleSwitch() {
        getStyleClass().setAll("toggle-switch");
    }

    /**
     * Creates a switch of a text, off.
     *
     * @param text what the switch turns on, such as {@code Word Wrap}
     */
    public ToggleSwitch(@NamedArg("text") String text) {
        this();
        setText(text);
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new ToggleSwitchSkin(this);
    }
}
