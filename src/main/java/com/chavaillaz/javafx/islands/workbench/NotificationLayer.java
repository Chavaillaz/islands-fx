package com.chavaillaz.javafx.islands.workbench;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Deque;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.util.Subscription;

/**
 * The layer over the workbench showing its notifications, stacked in the bottom right corner of the window, the latest
 * at the bottom. It lets the mouse through where it shows none. While {@link #MAX_SHOWN} notifications show, the next
 * ones wait for one of them to go. A notification showing follows its notification as it changes, held weakly by it:
 * an application keeping a notification lets the window showing it go once closed.
 * <p>
 * It carries the style class {@code notification-layer}. Each notification shows in a {@link NotificationBalloon}.
 */
final class NotificationLayer extends VBox {

    /** The most notifications showing at once, so that they never cover the window. */
    static final int MAX_SHOWN = 5;

    private final Deque<NotificationBalloon> waiting = new ArrayDeque<>();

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
        NotificationBalloon balloon = new NotificationBalloon(notification, this::remove);
        if (getChildren().size() < MAX_SHOWN) {
            reveal(balloon);
        } else {
            waiting.add(balloon);
        }
        // Held weakly as well, the layer holding the balloon while it shows or waits
        WeakReference<NotificationBalloon> shown = new WeakReference<>(balloon);
        return () -> {
            NotificationBalloon each = shown.get();
            if (each != null) {
                each.close();
            }
        };
    }

    /**
     * Gives the number of notifications waiting for one showing to go, for the tests to look into.
     */
    int getWaitingCount() {
        return waiting.size();
    }

    private void reveal(NotificationBalloon balloon) {
        getChildren().add(balloon);
        balloon.start();
    }

    /**
     * Removes a balloon closed, revealing the next one waiting in its place.
     */
    private void remove(NotificationBalloon balloon) {
        if (!waiting.remove(balloon) && getChildren().remove(balloon) && !waiting.isEmpty()) {
            reveal(waiting.remove());
        }
    }
}
