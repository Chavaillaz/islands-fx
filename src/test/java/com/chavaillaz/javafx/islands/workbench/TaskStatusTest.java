package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.ref.WeakReference;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.css.PseudoClass;
import javafx.scene.control.ProgressIndicator;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.util.Subscription;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("TaskStatus")
class TaskStatusTest {

    private static final PseudoClass RUNNING = PseudoClass.getPseudoClass("running");
    private static final PseudoClass FAILED = PseudoClass.getPseudoClass("failed");

    private final TaskStatus status = new TaskStatus();

    @Test
    @DisplayName("Tells a task running beside its progress, and takes no room once it is done")
    void tellsTaskRunning() {
        assertThat(status.isManaged()).isFalse();

        status.running("Loading records…");
        assertThat(status.isManaged()).isTrue();
        assertThat(status.getText()).isEqualTo("Loading records…");
        assertThat(status.getPseudoClassStates()).contains(RUNNING).doesNotContain(FAILED);
        assertThat(status.getGraphic()).isInstanceOfSatisfying(ProgressIndicator.class,
                indicator -> assertThat(indicator.isIndeterminate()).isTrue());

        status.running("Saving", 0.5);
        assertThat(((ProgressIndicator) status.getGraphic()).getProgress()).isEqualTo(0.5);

        status.done();
        assertThat(status.isManaged()).isFalse();
        assertThat(status.getPseudoClassStates()).doesNotContain(RUNNING, FAILED);
    }

    @Test
    @DisplayName("Tells a task failed, its details in its tooltip")
    void tellsTaskFailed() {
        status.failed("Could not load the records", "The server did not answer");

        assertThat(status.getPseudoClassStates()).contains(FAILED).doesNotContain(RUNNING);
        assertThat(status.getTooltip().getText()).isEqualTo("The server did not answer");
        assertThat(status.getGraphic()).isInstanceOfSatisfying(IconView.class,
                icon -> assertThat(icon.getIcon()).isEqualTo(Icons.ERROR));
    }

    @Test
    @DisplayName("Follows a worker of JavaFX, under its message while it runs, its title otherwise")
    void followsWorkerRunning() {
        DrivenWorker worker = new DrivenWorker();
        worker.title.set("Loading");
        status.follow(worker);
        assertThat(status.isVisible()).isFalse();

        worker.state.set(Worker.State.RUNNING);
        assertThat(status.getText()).isEqualTo("Loading");
        worker.message.set("Loading records…");
        worker.progress.set(0.4);
        assertThat(status.getText()).isEqualTo("Loading records…");
        assertThat(((ProgressIndicator) status.getGraphic()).getProgress()).isEqualTo(0.4);

        worker.state.set(Worker.State.SUCCEEDED);
        assertThat(status.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Follows the title a worker gives once running, while it tells no message")
    void followsTitleOfWorkerRunning() {
        DrivenWorker worker = new DrivenWorker();
        status.follow(worker);
        worker.state.set(Worker.State.RUNNING);

        worker.title.set("Exporting the orders");
        assertThat(status.getText()).isEqualTo("Exporting the orders");
        worker.message.set("Order 3 of 16");
        worker.title.set("Exporting");
        assertThat(status.getText()).isEqualTo("Order 3 of 16");
    }

    @Test
    @DisplayName("Follows the last worker it is given, those before it left alone, even once unsubscribed")
    void followsLastWorker() {
        DrivenWorker first = new DrivenWorker();
        first.title.set("Loading");
        first.state.set(Worker.State.RUNNING);
        Subscription firstFollowed = status.follow(first);
        DrivenWorker second = new DrivenWorker();
        second.title.set("Loading again");
        second.state.set(Worker.State.RUNNING);
        status.follow(second);

        first.state.set(Worker.State.SUCCEEDED);
        firstFollowed.unsubscribe();
        assertThat(status.isVisible()).isTrue();
        assertThat(status.getText()).isEqualTo("Loading again");
        second.state.set(Worker.State.SUCCEEDED);
        assertThat(status.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Lets a window closed go, though the application keeps the worker it followed and the subscription")
    void letsWindowClosedGo() throws InterruptedException {
        DrivenWorker kept = new DrivenWorker();
        kept.state.set(Worker.State.RUNNING);
        Workbench closing = new Workbench(false);
        TaskStatus shown = new TaskStatus();
        closing.getStatusBar().getWidgets().add(shown);
        Stage stage = new Stage();
        closing.createScene(stage);
        stage.show();
        Subscription followed = shown.follow(kept);
        stage.hide();

        WeakReference<Workbench> closed = new WeakReference<>(closing);
        closing = null;
        shown = null;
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
        kept.state.set(Worker.State.SUCCEEDED);
        followed.unsubscribe();
    }

    @Test
    @DisplayName("Follows a worker of JavaFX failing, until unsubscribed")
    void followsWorkerFailing() {
        DrivenWorker worker = new DrivenWorker();
        worker.title.set("Saving the order");
        Subscription subscription = status.follow(worker);
        worker.exception.set(new IllegalStateException("The server did not answer"));
        worker.state.set(Worker.State.FAILED);

        assertThat(status.getPseudoClassStates()).contains(FAILED);
        assertThat(status.getText()).isEqualTo("Saving the order");
        assertThat(status.getTooltip().getText()).isEqualTo("The server did not answer");

        subscription.unsubscribe();
        assertThat(status.isVisible()).isFalse();
        worker.state.set(Worker.State.RUNNING);
        assertThat(status.isVisible()).isFalse();
    }
}
