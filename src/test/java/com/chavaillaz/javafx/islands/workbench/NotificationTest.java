package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javafx.animation.Animation;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.Subscription;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.control.Tone;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Notifications")
class NotificationTest {

    private final Workbench workbench = new Workbench(false);
    private final NotificationLayer layer = workbench.getNotifications();

    @Test
    @DisplayName("Shows a notification of its tone, title, text and actions, until one is performed")
    void showsNotification() {
        SimpleBooleanProperty retried = new SimpleBooleanProperty();
        workbench.showNotification(Notification.builder(Tone.DANGER, "Could not load the records")
                .text("The server did not answer")
                .actions(Action.builder("test.retry", "Retry").handler(() -> retried.set(true)).build())
                .build());

        NotificationLayer.Balloon balloon = (NotificationLayer.Balloon) layer.getChildren().getFirst();
        assertThat(balloon.getStyleClass()).contains("notification");
        assertThat(balloon.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("danger"));
        assertThat(balloon.getTimer()).isNull();
        assertThat(descendants(balloon).filter(IconView.class::isInstance).map(IconView.class::cast))
                .first().satisfies(icon -> assertThat(icon.getIcon()).isEqualTo(Icons.ERROR));
        assertThat(descendants(balloon).filter(Label.class::isInstance).map(node -> ((Label) node).getText()))
                .contains("Could not load the records", "The server did not answer");

        descendants(balloon).filter(Hyperlink.class::isInstance).map(Hyperlink.class::cast).findFirst()
                .orElseThrow().fire();
        assertThat(retried.get()).isTrue();
        assertThat(layer.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Closes a notification from its button, or when the application unsubscribes")
    void closesNotification() {
        workbench.showNotification(Notification.builder(Tone.WARNING, "Disk almost full").build());
        Subscription saved = workbench.showNotification(Notification.builder(Tone.SUCCESS, "Saved").build());
        assertThat(layer.getChildren()).hasSize(2);

        saved.unsubscribe();
        assertThat(layer.getChildren()).hasSize(1);
        descendants((NotificationLayer.Balloon) layer.getChildren().getFirst())
                .filter(ButtonBase.class::isInstance).map(ButtonBase.class::cast).findFirst().orElseThrow().fire();
        assertThat(layer.getChildren()).isEmpty();
        assertThat(layer.isPickOnBounds()).isFalse();
    }

    @Test
    @DisplayName("Lets a notification go away by itself after its timeout, held back while the mouse rests on it")
    void goesAwayAfterTimeout() {
        workbench.showNotification(Notification.builder(Tone.INFO, "Records loaded").build());
        NotificationLayer.Balloon balloon = (NotificationLayer.Balloon) layer.getChildren().getFirst();
        Animation timer = balloon.getTimer();

        assertThat(timer).isNotNull();
        assertThat(timer.getTotalDuration()).isEqualTo(Notification.DEFAULT_TIMEOUT);
        assertThat(timer.getStatus()).isEqualTo(Animation.Status.RUNNING);

        timer.getOnFinished().handle(null);
        assertThat(layer.getChildren()).isEmpty();
    }

    @Test
    @DisplayName("Keeps a warning or a danger until closed, unless given a timeout")
    void keepsWarningsUntilClosed() {
        assertThat(Notification.builder(Tone.WARNING, "Warning").build().getTimeout()).isEqualTo(Duration.INDEFINITE);
        assertThat(Notification.builder(Tone.DANGER, "Danger").timeout(Duration.seconds(3)).build().getTimeout())
                .isEqualTo(Duration.seconds(3));
        assertThat(Notification.builder(Tone.NEUTRAL, "Neutral").build().getText()).isEmpty();
    }

    @Test
    @DisplayName("Shows no text for a text missing, such as the message an exception lacks")
    void showsNoTextMissing() {
        workbench.showNotification(Notification.builder(Tone.DANGER, "Could not load the records")
                .text(new IllegalStateException().getMessage())
                .build());

        NotificationLayer.Balloon balloon = (NotificationLayer.Balloon) layer.getChildren().getFirst();
        assertThat(texts(balloon)).containsExactly("Could not load the records");
    }

    @Test
    @DisplayName("Follows a notification changing while it shows, its timeout starting again for another tone")
    void followsNotificationChanging() {
        Notification export = Notification.builder(Tone.INFO, "Exporting the orders")
                .timeout(Duration.INDEFINITE)
                .build();
        workbench.showNotification(export);
        NotificationLayer.Balloon balloon = (NotificationLayer.Balloon) layer.getChildren().getFirst();
        assertThat(balloon.getTimer()).isNull();

        export.setText("Order 4 of 20");
        export.getActions().add(Action.builder("test.cancel", "Cancel").handler(() -> { }).build());
        assertThat(texts(balloon)).containsExactly("Exporting the orders", "Order 4 of 20");
        assertThat(descendants(balloon).filter(Hyperlink.class::isInstance)).hasSize(1);

        export.setTone(Tone.SUCCESS);
        export.setTitle("Orders exported");
        export.setText(null);
        export.getActions().clear();
        export.setTimeout(null);
        assertThat(balloon.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("success"))
                .doesNotContain(PseudoClass.getPseudoClass("info"));
        assertThat(descendants(balloon).filter(IconView.class::isInstance).map(IconView.class::cast))
                .first().satisfies(icon -> assertThat(icon.getIcon()).isEqualTo(Icons.SUCCESS));
        assertThat(texts(balloon)).containsExactly("Orders exported");
        assertThat(descendants(balloon).filter(Hyperlink.class::isInstance)).isEmpty();
        assertThat(balloon.getTimer()).isNotNull().satisfies(timer -> {
            assertThat(timer.getTotalDuration()).isEqualTo(Notification.DEFAULT_TIMEOUT);
            assertThat(timer.getStatus()).isEqualTo(Animation.Status.RUNNING);
        });
    }

    @Test
    @DisplayName("Stops following a notification once closed, which shows again as it became")
    void stopsFollowingOnceClosed() {
        Notification saved = Notification.builder(Tone.SUCCESS, "Saved").build();
        Subscription shown = workbench.showNotification(saved);
        NotificationLayer.Balloon balloon = (NotificationLayer.Balloon) layer.getChildren().getFirst();
        shown.unsubscribe();

        saved.setTitle("Saved again");
        assertThat(texts(balloon)).containsExactly("Saved");
        workbench.showNotification(saved);
        assertThat(texts((NotificationLayer.Balloon) layer.getChildren().getFirst())).containsExactly("Saved again");
    }

    @Test
    @DisplayName("Lets a window closed go, though the application keeps a notification showing there to close it")
    void letsWindowClosedGo() throws InterruptedException {
        Notification kept = Notification.builder(Tone.WARNING, "The connection was lost").build();
        Workbench closing = new Workbench(false);
        Stage stage = new Stage();
        closing.createScene(stage);
        stage.show();
        Subscription shown = closing.showNotification(kept);
        stage.hide();

        WeakReference<Workbench> closed = new WeakReference<>(closing);
        closing = null;
        stage = null;
        Object pulses = new Object();
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(event -> Platform.exitNestedEventLoop(pulses, null));
        pause.play();
        Platform.enterNestedEventLoop(pulses);
        for (int attempt = 0; attempt < 20 && closed.get() != null; attempt++) {
            System.gc();
            Thread.sleep(20);
        }
        assertThat(closed.get()).isNull();
        kept.setText("Reconnecting");
        shown.unsubscribe();
    }

    @Test
    @DisplayName("Shows five notifications at most, the next ones waiting for one of them to go")
    void queuesNotificationsBeyondFive() {
        List<Subscription> shown = new ArrayList<>();
        for (int count = 0; count < NotificationLayer.MAX_SHOWN + 2; count++) {
            shown.add(workbench.showNotification(Notification.builder(Tone.DANGER, "Failure " + count).build()));
        }
        assertThat(layer.getChildren()).hasSize(NotificationLayer.MAX_SHOWN);
        assertThat(layer.getWaitingCount()).isEqualTo(2);

        shown.getLast().unsubscribe();
        assertThat(layer.getWaitingCount()).isEqualTo(1);
        shown.getFirst().unsubscribe();
        shown.getFirst().unsubscribe();
        assertThat(layer.getChildren()).hasSize(NotificationLayer.MAX_SHOWN);
        assertThat(layer.getWaitingCount()).isZero();
        assertThat(descendants((Parent) layer.getChildren().getLast()).filter(Label.class::isInstance)
                .map(node -> ((Label) node).getText())).contains("Failure " + NotificationLayer.MAX_SHOWN);
    }

    @Test
    @DisplayName("Refuses a timeout negative or unknown")
    void refusesInvalidTimeout() {
        Notification.Builder builder = Notification.builder(Tone.INFO, "Saved");

        assertThatIllegalArgumentException().isThrownBy(() -> builder.timeout(Duration.seconds(-1)));
        assertThatIllegalArgumentException().isThrownBy(() -> builder.timeout(Duration.UNKNOWN));
        Notification notification = builder.timeout(Duration.ZERO).build();
        assertThat(notification.getTimeout()).isEqualTo(Duration.ZERO);

        assertThatIllegalArgumentException().isThrownBy(() -> notification.setTimeout(Duration.seconds(-2)));
        notification.timeoutProperty().set(Duration.UNKNOWN);
        assertThat(notification.getTimeout()).isEqualTo(Notification.DEFAULT_TIMEOUT);
        notification.setTone(Tone.DANGER);
        assertThat(notification.getTimeout()).isEqualTo(Duration.INDEFINITE);
    }

    /**
     * Gives the texts a balloon shows, those of its labels hidden left out.
     */
    private static List<String> texts(Parent balloon) {
        return descendants(balloon).filter(Label.class::isInstance).filter(Node::isVisible)
                .map(node -> ((Label) node).getText())
                .toList();
    }

    private static Stream<Node> descendants(Parent parent) {
        return parent.getChildrenUnmodifiable().stream()
                .flatMap(child -> child instanceof Parent nested
                        ? Stream.concat(Stream.of(child), descendants(nested))
                        : Stream.of(child));
    }
}
