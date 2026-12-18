package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNullElse;

import java.util.function.Consumer;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WeakChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.WeakListChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.control.Tone;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The balloon showing a notification, following it while it shows, and closing itself after its timeout while the mouse
 * does not rest on it.
 * <p>
 * It carries the style class {@code notification} and the pseudo-class of its tone, its icon {@code notification-icon},
 * its title {@code notification-title}, its text {@code notification-text}, and its links {@code notification-action}.
 */
final class NotificationBalloon extends VBox {

    /** The width of a notification, in pixels. */
    private static final double WIDTH = 360;

    private final Notification notification;
    private final Consumer<NotificationBalloon> onClosed;
    private final IconView icon = new IconView();
    private final Label title = new Label();
    private final Label text = new Label();
    private final FlowPane links = new FlowPane();
    private final PauseTransition timer = new PauseTransition();
    private final ChangeListener<Tone> showingTone = (observable, previous, current) -> {
        pseudoClassStateChanged(requireNonNullElse(previous, Tone.NEUTRAL).pseudoClass(), false);
        showTone();
        startTimeout();
    };
    private final ChangeListener<@Nullable Duration> restartingTimeout =
            (observable, previous, current) -> startTimeout();
    private final ChangeListener<String> showingTitle = (observable, previous, current) -> showTitle();
    private final ChangeListener<String> showingText = (observable, previous, current) -> showText();
    private final ListChangeListener<Action> showingLinks = change -> showLinks();
    private Subscription following = Subscription.EMPTY;
    private boolean timing;

    /**
     * Creates a balloon showing a notification once started.
     *
     * @param notification the notification
     * @param onClosed     called with the balloon once it closes
     */
    NotificationBalloon(Notification notification, Consumer<NotificationBalloon> onClosed) {
        this.notification = notification;
        this.onClosed = onClosed;
        getStyleClass().add("notification");
        setPrefWidth(WIDTH);
        setMaxWidth(WIDTH);

        icon.getStyleClass().add("notification-icon");
        title.getStyleClass().add("notification-title");
        title.setWrapText(true);
        title.setMnemonicParsing(false);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Button close = new Button(Texts.get("close"));
        ActionButtons.decorate(close, Icons.CLOSE);
        close.setOnAction(event -> close());
        HBox header = new HBox(8, icon, title, spacer, close);
        header.setAlignment(Pos.TOP_LEFT);

        text.getStyleClass().add("notification-text");
        text.setWrapText(true);
        text.setMnemonicParsing(false);
        text.managedProperty().bind(text.visibleProperty());
        links.getStyleClass().add("notification-actions");
        links.managedProperty().bind(links.visibleProperty());
        getChildren().addAll(header, text, links);

        timer.setOnFinished(event -> close());
        hoverProperty().subscribe((wasHovered, hovered) -> {
            if (hovered) {
                timer.stop();
            } else if (timing) {
                timer.playFromStart();
            }
        });
    }

    /**
     * Gives the timer closing the balloon, for the tests to finish it.
     *
     * @return the timer, or {@code null} while the notification stays until closed
     */
    @Nullable PauseTransition getTimer() {
        return timing ? timer : null;
    }

    /**
     * Shows the notification as it stands, then as it changes, its timeout starting.
     */
    void start() {
        WeakListChangeListener<Action> links = new WeakListChangeListener<>(showingLinks);
        notification.getActions().addListener(links);
        following = follow(notification.toneProperty(), showingTone)
                .and(follow(notification.timeoutProperty(), restartingTimeout))
                .and(follow(notification.titleProperty(), showingTitle))
                .and(follow(notification.textProperty(), showingText))
                .and(() -> notification.getActions().removeListener(links));
        showTone();
        showTitle();
        showText();
        showLinks();
        startTimeout();
    }

    /**
     * Follows a value of the notification through a listener the balloon holds, which the notification holds
     * weakly.
     */
    private static <T> Subscription follow(ObservableValue<T> value, ChangeListener<T> listener) {
        WeakChangeListener<T> weakListener = new WeakChangeListener<>(listener);
        value.addListener(weakListener);
        return () -> value.removeListener(weakListener);
    }

    /**
     * Closes the balloon, which stops following its notification and its timeout.
     */
    void close() {
        following.unsubscribe();
        following = Subscription.EMPTY;
        timing = false;
        timer.stop();
        onClosed.accept(this);
    }

    private void showTone() {
        Tone tone = notification.getTone();
        pseudoClassStateChanged(tone.pseudoClass(), true);
        icon.setIcon(tone.icon());
    }

    private void showTitle() {
        title.setText(notification.getTitle());
    }

    private void showText() {
        text.setText(notification.getText());
        text.setVisible(!notification.getText().isEmpty());
    }

    private void showLinks() {
        links.getChildren().setAll(notification.getActions().stream().map(this::link).toList());
        links.setVisible(!links.getChildren().isEmpty());
    }

    /**
     * Starts the timeout of the notification again, from its whole length, unless it stays until closed.
     */
    private void startTimeout() {
        timer.stop();
        Duration timeout = notification.getTimeout();
        timing = !timeout.isIndefinite();
        if (timing) {
            timer.setDuration(timeout);
            if (!isHover()) {
                timer.playFromStart();
            }
        }
    }

    private ButtonBase link(Action action) {
        Hyperlink link = new Hyperlink();
        link.textProperty().bind(action.textProperty());
        link.getStyleClass().add("notification-action");
        link.setMnemonicParsing(false);
        link.disableProperty().bind(action.disabledProperty());
        link.setOnAction(event -> {
            close();
            action.perform();
        });
        return link;
    }
}
