package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;
import static javafx.collections.FXCollections.observableArrayList;

import java.util.List;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.util.Duration;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.control.Tone;

/**
 * A message the {@link Workbench} shows in a balloon over the bottom right corner of the window, above the status bar:
 * an icon and a title after its {@link Tone}, a text, and links to the actions it offers, such as retrying what failed.
 * <p>
 * A notification goes away after its timeout, which the mouse resting on it holds back, or once closed by the user, by
 * one of its actions, or by the application. A warning or a danger stays until closed, unless given a timeout.
 * <p>
 * Its parts are properties, which the balloon showing it follows, such as a notification telling a task running that
 * turns into one telling it done. Giving it another tone or timeout starts its timeout again.
 */
public final class Notification {

    /** The time a notification shows unless told otherwise, but for a warning or a danger. */
    public static final Duration DEFAULT_TIMEOUT = Duration.seconds(8);

    private final ObjectProperty<Tone> tone;
    private final StringProperty title;
    private final StringProperty text;
    private final ObservableList<Action> actions;
    private final ObjectProperty<@Nullable Duration> timeout;

    private Notification(Builder builder) {
        tone = new SimpleObjectProperty<>(this, "tone", builder.tone);
        title = new SimpleStringProperty(this, "title", builder.title);
        text = new SimpleStringProperty(this, "text", builder.text);
        actions = observableArrayList(builder.actions);
        timeout = new SimpleObjectProperty<>(this, "timeout", builder.timeout);
    }

    /**
     * Starts describing a notification.
     *
     * @param tone  the tone, telling at a glance how things stand
     * @param title the title, in a few words
     * @return the builder of the notification
     */
    public static Builder builder(Tone tone, String title) {
        return new Builder(tone, title);
    }

    /**
     * Gives the tone of the notification, which its icon shows.
     *
     * @return the property of the tone, neutral while {@code null}
     */
    public ObjectProperty<Tone> toneProperty() {
        return tone;
    }

    /**
     * Gives the tone of the notification.
     *
     * @return the tone
     */
    public Tone getTone() {
        return requireNonNullElse(tone.get(), Tone.NEUTRAL);
    }

    /**
     * Changes the tone of the notification, its timeout starting again.
     *
     * @param tone the tone
     */
    public void setTone(Tone tone) {
        this.tone.set(tone);
    }

    /**
     * Gives the title of the notification.
     *
     * @return the property of the title
     */
    public StringProperty titleProperty() {
        return title;
    }

    /**
     * Gives the title of the notification.
     *
     * @return the title
     */
    public String getTitle() {
        return requireNonNullElse(title.get(), "");
    }

    /**
     * Changes the title of the notification.
     *
     * @param title the title, in a few words
     */
    public void setTitle(String title) {
        this.title.set(title);
    }

    /**
     * Gives the text under the title.
     *
     * @return the property of the text, empty for none
     */
    public StringProperty textProperty() {
        return text;
    }

    /**
     * Gives the text under the title.
     *
     * @return the text, empty for none
     */
    public String getText() {
        return requireNonNullElse(text.get(), "");
    }

    /**
     * Changes the text under the title.
     *
     * @param text the text, telling more, or {@code null} for none
     */
    public void setText(@Nullable String text) {
        this.text.set(requireNonNullElse(text, ""));
    }

    /**
     * Gives the actions the notification offers, shown as links, each closing it once performed.
     *
     * @return the modifiable list of the actions, in the order of their links
     */
    public ObservableList<Action> getActions() {
        return actions;
    }

    /**
     * Gives the time the notification shows before going away by itself, when told one.
     *
     * @return the property of the time, holding {@code null} to show after the tone: {@link #DEFAULT_TIMEOUT}, or
     *         until closed for a warning or a danger; a time negative or unknown counts as none told
     */
    public ObjectProperty<@Nullable Duration> timeoutProperty() {
        return timeout;
    }

    /**
     * Gives the time the notification shows before going away by itself, the one told or the one of its tone.
     *
     * @return the time, {@link Duration#INDEFINITE} for a notification staying until closed
     */
    public Duration getTimeout() {
        Duration told = timeout.get();
        if (told != null && valid(told)) {
            return told;
        }
        Tone shown = getTone();
        return shown == Tone.WARNING || shown == Tone.DANGER ? Duration.INDEFINITE : DEFAULT_TIMEOUT;
    }

    /**
     * Changes the time the notification shows before going away by itself, starting it again.
     *
     * @param timeout the time, {@link Duration#INDEFINITE} to stay until closed, or {@code null} to show after the tone
     * @throws IllegalArgumentException when the time is negative or unknown
     */
    public void setTimeout(@Nullable Duration timeout) {
        this.timeout.set(checked(timeout));
    }

    private static boolean valid(Duration timeout) {
        return !timeout.isUnknown() && !timeout.lessThan(Duration.ZERO);
    }

    private static @Nullable Duration checked(@Nullable Duration timeout) {
        if (timeout != null && !valid(timeout)) {
            throw new IllegalArgumentException("A notification cannot show for " + timeout);
        }
        return timeout;
    }

    /**
     * Describes a notification, step by step, before {@link #build() building} it.
     */
    public static final class Builder {

        private final Tone tone;
        private final String title;
        private String text = "";
        private List<Action> actions = List.of();
        private @Nullable Duration timeout;

        private Builder(Tone tone, String title) {
            this.tone = requireNonNull(tone, "tone");
            this.title = requireNonNull(title, "title");
        }

        /**
         * Gives the notification a text under its title.
         *
         * @param text the text, telling more, or {@code null} for none, such as the message an exception may lack
         * @return this builder
         */
        public Builder text(@Nullable String text) {
            this.text = requireNonNullElse(text, "");
            return this;
        }

        /**
         * Gives the notification actions, shown as links under its text.
         *
         * @param actions the actions, in the order of their links
         * @return this builder
         */
        public Builder actions(Action... actions) {
            this.actions = List.of(actions);
            return this;
        }

        /**
         * Gives the time the notification shows before going away by itself, {@link #DEFAULT_TIMEOUT} unless told
         * otherwise, or until closed for a warning or a danger.
         *
         * @param timeout the time, {@link Duration#INDEFINITE} to stay until closed
         * @return this builder
         * @throws IllegalArgumentException when the time is negative or unknown
         */
        public Builder timeout(Duration timeout) {
            this.timeout = checked(requireNonNull(timeout, "timeout"));
            return this;
        }

        /**
         * Builds the notification described.
         *
         * @return the notification
         */
        public Notification build() {
            return new Notification(this);
        }
    }
}
