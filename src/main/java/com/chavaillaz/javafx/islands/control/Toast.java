package com.chavaillaz.javafx.islands.control;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import javafx.animation.PauseTransition;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PopupControl;
import javafx.scene.control.Skin;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

import org.jspecify.annotations.Nullable;

/**
 * A short message over the bottom of a window, such as telling that something was copied, going away by itself after
 * a while, unless the mouse rests on it, or once clicked. It needs no workbench, unlike the notifications.
 * <p>
 * A window shows one toast at a time, a new one replacing the former. As a menu, it takes the stylesheets of its
 * window. It carries the style class {@code toast} and the pseudo-class of its {@link Tone}, its icon
 * {@code toast-icon} and its text {@code toast-text}.
 */
public final class Toast extends PopupControl {

    /** The gap between the toast and the bottom of its window, in pixels. */
    public static final double MARGIN = 48;

    /** How long a toast shows unless told otherwise. */
    public static final Duration DEFAULT_DURATION = Duration.seconds(4);

    private final StringProperty text = new SimpleStringProperty(this, "text", "");
    private final ObjectProperty<Tone> tone = new SimpleObjectProperty<>(this, "tone", Tone.NEUTRAL);
    private final ObjectProperty<Duration> duration =
            new SimpleObjectProperty<>(this, "duration", DEFAULT_DURATION);
    private final PauseTransition timer = new PauseTransition();

    /**
     * Creates a toast without text, of a neutral tone.
     */
    public Toast() {
        getStyleClass().add("toast");
        setAnchorLocation(AnchorLocation.CONTENT_TOP_LEFT);
        // A popup hiding on Escape takes the key from the controls of its window
        setHideOnEscape(false);
        timer.setOnFinished(event -> hide());
        // Handled rather than set, the application keeping onHidden for itself
        addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> {
            timer.stop();
            Window owner = getOwnerWindow();
            if (owner != null) {
                owner.getProperties().remove(Toast.class, this);
            }
        });
    }

    /**
     * Creates a toast.
     *
     * @param text the message
     * @param tone the tone, such as {@link Tone#SUCCESS} for something done
     */
    public Toast(String text, Tone tone) {
        this();
        setText(text);
        setTone(tone);
    }

    /**
     * Shows a message over the bottom of a window, for {@link #DEFAULT_DURATION}.
     *
     * @param owner the window, showing
     * @param text  the message
     * @param tone  the tone, such as {@link Tone#SUCCESS} for something done
     * @return the toast shown
     * @throws IllegalStateException when the window is not showing
     */
    public static Toast show(Window owner, String text, Tone tone) {
        Toast toast = new Toast(text, tone);
        toast.show(owner);
        return toast;
    }

    /**
     * Gives the message.
     *
     * @return the property of the message
     */
    public StringProperty textProperty() {
        return text;
    }

    /**
     * Gives the message.
     *
     * @return the message, empty for none
     */
    public String getText() {
        return requireNonNullElse(text.get(), "");
    }

    /**
     * Changes the message.
     *
     * @param text the message
     */
    public void setText(String text) {
        this.text.set(text);
    }

    /**
     * Gives the tone of the toast, which its icon and colors follow.
     *
     * @return the property of the tone, neutral unless told otherwise, or while {@code null}
     */
    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    /**
     * Gives the tone of the toast.
     *
     * @return the tone
     */
    public Tone getTone() {
        return requireNonNullElse(tone.get(), Tone.NEUTRAL);
    }

    /**
     * Changes the tone of the toast.
     *
     * @param tone the tone
     */
    public void setTone(Tone tone) {
        this.tone.set(tone);
    }

    /**
     * Gives how long the toast shows, counted again once the mouse leaves it.
     *
     * @return the property of the duration, {@link #DEFAULT_DURATION} unless told otherwise, or while {@code null},
     *         negative or unknown
     */
    public ObjectProperty<Duration> durationProperty() {
        return duration;
    }

    /**
     * Gives how long the toast shows.
     *
     * @return the duration, {@link Duration#INDEFINITE} for a toast staying until clicked
     */
    public Duration getDuration() {
        Duration told = duration.get();
        return told != null && valid(told) ? told : DEFAULT_DURATION;
    }

    /**
     * Changes how long the toast shows, taken into account at its next show.
     *
     * @param duration the duration, {@link Duration#INDEFINITE} for a toast staying until clicked
     * @throws IllegalArgumentException when the duration is negative or unknown
     */
    public void setDuration(Duration duration) {
        if (!valid(duration)) {
            throw new IllegalArgumentException("A toast cannot show for " + duration);
        }
        this.duration.set(duration);
    }

    private static boolean valid(Duration duration) {
        return !duration.isUnknown() && !duration.lessThan(Duration.ZERO);
    }

    /**
     * Shows the toast centered over the bottom of a window, replacing the toast the window showed.
     *
     * @param owner the window, showing
     * @throws IllegalStateException when the window is not showing
     */
    @Override
    public void show(Window owner) {
        Scene scene = requireNonNull(owner, "owner").getScene();
        if (!owner.isShowing() || scene == null) {
            throw new IllegalStateException("The owner of a toast is not showing");
        }
        // A popup cannot change its window while showing
        if (isShowing() && getOwnerWindow() != owner) {
            hide();
        }
        if (owner.getProperties().get(Toast.class) instanceof Toast former && former != this) {
            former.hide();
        }
        owner.getProperties().put(Toast.class, this);
        // Styled as it will show, so that its size is known before it shows
        getScene().getStylesheets().setAll(scene.getStylesheets());
        getScene().getRoot().applyCss();
        // The popup measures a wrapped text on one line, so its content is measured at its width
        Node content = getSkin().getNode();
        double width = content.prefWidth(-1);
        double height = content.prefHeight(width);
        show(owner, owner.getX() + (owner.getWidth() - width) / 2,
                owner.getY() + owner.getHeight() - height - MARGIN);
        restartTimer();
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new ToastSkin(this);
    }

    /**
     * Gives the timer hiding the toast, for the tests to end it.
     *
     * @return the timer, or {@code null} while the toast stays until clicked
     */
    @Nullable PauseTransition getTimer() {
        return getDuration().isIndefinite() ? null : timer;
    }

    /**
     * Counts the duration of the toast from now on.
     */
    void restartTimer() {
        timer.stop();
        Duration shown = getDuration();
        if (!shown.isIndefinite()) {
            timer.setDuration(shown);
            timer.playFromStart();
        }
    }

    /**
     * Stops counting the duration of the toast, while the mouse rests on it.
     */
    void pauseTimer() {
        timer.stop();
    }
}
