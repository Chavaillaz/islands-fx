package com.chavaillaz.fx.islands.workbench;

import static java.util.Objects.requireNonNullElse;

import java.util.ArrayDeque;
import java.util.Deque;

import javafx.animation.PauseTransition;
import javafx.collections.ListChangeListener;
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

import com.chavaillaz.fx.islands.action.Action;
import com.chavaillaz.fx.islands.action.ActionButtons;
import com.chavaillaz.fx.islands.control.Tone;
import com.chavaillaz.fx.islands.icon.IconView;
import com.chavaillaz.fx.islands.icon.Icons;
import com.chavaillaz.fx.islands.internal.Texts;

/**
 * The layer over the workbench showing its notifications, stacked in the bottom right corner of the window, the latest
 * at the bottom. It lets the mouse through where it shows none. While {@link #MAX_SHOWN} notifications show, the next
 * ones wait for one of them to go. A notification showing follows its notification as it changes.
 * <p>
 * It carries the style class {@code notification-layer}. A notification carries the style class {@code notification}
 * and the pseudo-class of its tone, its icon {@code notification-icon}, its title {@code notification-title}, its text
 * {@code notification-text}, and its links {@code notification-action}.
 */
final class NotificationLayer extends VBox {

    /** The width of a notification, in pixels. */
    static final double WIDTH = 360;

    /** The most notifications showing at once, so that they never cover the window. */
    static final int MAX_SHOWN = 5;

    private final Deque<Balloon> waiting = new ArrayDeque<>();

    NotificationLayer() {
        getStyleClass().add("notification-layer");
        setAlignment(Pos.BOTTOM_RIGHT);
        setFillWidth(false);
        setPickOnBounds(false);
    }

    /**
     * Shows a notification, under those showing, or once one of them goes while {@link #MAX_SHOWN} show.
     *
     * @param notification the notification
     * @return the subscription, which closes the notification once unsubscribed
     */
    Subscription show(Notification notification) {
        Balloon balloon = new Balloon(notification);
        if (getChildren().size() < MAX_SHOWN) {
            reveal(balloon);
        } else {
            waiting.add(balloon);
        }
        return balloon::close;
    }

    /**
     * Gives the number of notifications waiting for one showing to go, for the tests to look into.
     */
    int getWaitingCount() {
        return waiting.size();
    }

    private void reveal(Balloon balloon) {
        getChildren().add(balloon);
        balloon.start();
    }

    /**
     * The balloon showing a notification, following it while it shows, and closing itself after its timeout while the
     * mouse does not rest on it.
     */
    final class Balloon extends VBox {

        private final Notification notification;
        private final IconView icon = new IconView();
        private final Label title = new Label();
        private final Label text = new Label();
        private final FlowPane links = new FlowPane();
        private final PauseTransition timer = new PauseTransition();
        private final ListChangeListener<Action> showingLinks = change -> showLinks();
        private Subscription following = Subscription.EMPTY;
        private boolean timing;

        private Balloon(Notification notification) {
            this.notification = notification;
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
        private void start() {
            following = notification.toneProperty().subscribe((previous, current) -> {
                pseudoClassStateChanged(requireNonNullElse(previous, Tone.NEUTRAL).pseudoClass(), false);
                showTone();
                startTimeout();
            }).and(notification.timeoutProperty().subscribe((previous, current) -> startTimeout()))
                    .and(notification.titleProperty().subscribe(value -> title.setText(notification.getTitle())))
                    .and(notification.textProperty().subscribe(value -> showText()));
            notification.getActions().addListener(showingLinks);
            following = following.and(() -> notification.getActions().removeListener(showingLinks));
            showTone();
            showLinks();
            startTimeout();
        }

        private void close() {
            following.unsubscribe();
            following = Subscription.EMPTY;
            timing = false;
            timer.stop();
            if (!waiting.remove(this) && NotificationLayer.this.getChildren().remove(this) && !waiting.isEmpty()) {
                reveal(waiting.remove());
            }
        }

        private void showTone() {
            Tone tone = notification.getTone();
            pseudoClassStateChanged(tone.pseudoClass(), true);
            icon.setIcon(tone.icon());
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
}
