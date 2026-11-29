package com.chavaillaz.javafx.islands.control;

import static java.util.Objects.requireNonNullElse;
import static javafx.collections.FXCollections.observableArrayList;

import javafx.beans.NamedArg;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.WritableValue;
import javafx.collections.ObservableList;
import javafx.css.StyleableProperty;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;

/**
 * A bar telling something about the view it stands in, such as records shown out of date: the icon of its
 * {@link Tone}, a text, links to the actions it offers, and a button closing it when it can be closed.
 * <p>
 * Closing it hides it, and it takes no room while hidden. It carries the style class {@code banner} and the
 * pseudo-class of its tone, its icon {@code banner-icon}, its text {@code banner-text}, its links
 * {@code banner-action} and its button {@code banner-close}. Its corners are rounded, unless it has the style class
 * {@code edge-to-edge}, for a banner along the edge of an island. An FXML file declares it as
 * {@code <Banner tone="WARNING" text="The records are two hours old"/>}.
 */
public final class Banner extends Control {

    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone", Tone.INFO);
    private final StringProperty text = new SimpleStringProperty(this, "text", "");
    private final BooleanProperty closable = new SimpleBooleanProperty(this, "closable");
    private final ObservableList<Action> actions = observableArrayList();

    /**
     * Creates a banner informing of nothing yet, which cannot be closed.
     */
    public Banner() {
        getStyleClass().add("banner");
        // Takes no focus, as a label: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
        managedProperty().bind(visibleProperty());
        pseudoClassStateChanged(Tone.INFO.pseudoClass(), true);
        tone.subscribe((previous, current) -> {
            pseudoClassStateChanged(shown(previous).pseudoClass(), false);
            pseudoClassStateChanged(shown(current).pseudoClass(), true);
        });
    }

    /**
     * Creates a banner of a tone and a text, which cannot be closed.
     *
     * @param tone the tone, telling at a glance how things stand
     * @param text what the banner tells
     */
    public Banner(@NamedArg("tone") Tone tone, @NamedArg("text") String text) {
        this();
        setTone(tone);
        setText(text);
    }

    /**
     * Gives the tone of the banner, which its icon and its colors show.
     *
     * @return the property of the tone, {@link Tone#INFO} unless told otherwise, or while {@code null}
     */
    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    /**
     * Gives the tone of the banner.
     *
     * @return the tone
     */
    public Tone getTone() {
        return shown(tone.get());
    }

    /**
     * Changes the tone of the banner.
     *
     * @param tone the tone
     */
    public void setTone(Tone tone) {
        this.tone.set(tone);
    }

    /**
     * Gives what the banner tells.
     *
     * @return the property of the text
     */
    public StringProperty textProperty() {
        return text;
    }

    /**
     * Gives what the banner tells.
     *
     * @return the text
     */
    public String getText() {
        return requireNonNullElse(text.get(), "");
    }

    /**
     * Changes what the banner tells.
     *
     * @param text the text
     */
    public void setText(String text) {
        this.text.set(text);
    }

    /**
     * Gives whether the banner shows a button closing it.
     *
     * @return the property telling whether it can be closed, {@code false} unless told otherwise
     */
    public BooleanProperty closableProperty() {
        return closable;
    }

    /**
     * Tells whether the banner shows a button closing it.
     *
     * @return {@code true} when it can be closed
     */
    public boolean isClosable() {
        return closable.get();
    }

    /**
     * Changes whether the banner shows a button closing it.
     *
     * @param closable {@code true} to show it
     */
    public void setClosable(boolean closable) {
        this.closable.set(closable);
    }

    /**
     * Gives the actions the banner offers, shown as links after its text, such as loading the records again.
     *
     * @return the modifiable list of the actions, in the order of their links
     */
    public ObservableList<Action> getActions() {
        return actions;
    }

    /**
     * Closes the banner, as its button does: it hides, taking no room any more.
     */
    public void close() {
        setVisible(false);
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new BannerSkin(this);
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }

    private static Tone shown(@Nullable Tone tone) {
        return requireNonNullElse(tone, Tone.INFO);
    }
}
