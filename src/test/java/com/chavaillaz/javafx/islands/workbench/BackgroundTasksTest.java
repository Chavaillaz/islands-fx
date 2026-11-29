package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.ref.WeakReference;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;

@ExtendWith(JavaFxExtension.class)
@DisplayName("BackgroundTasks")
class BackgroundTasksTest {

    private final BackgroundTasks tasks = new BackgroundTasks();
    private final Stage stage = new Stage();

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    private BackgroundTasksSkin shown() {
        stage.setScene(new Scene(new StackPane(tasks), 400, 200));
        stage.show();
        tasks.applyCss();
        return (BackgroundTasksSkin) tasks.getSkin();
    }

    private static DrivenWorker running(String title, String message) {
        DrivenWorker worker = new DrivenWorker();
        worker.title.set(title);
        worker.message.set(message);
        worker.state.set(Worker.State.RUNNING);
        return worker;
    }

    @Test
    @DisplayName("Takes no room while no task runs")
    void takesNoRoomWithoutTasks() {
        assertThat(tasks.getStyleClass()).contains("background-tasks");
        assertThat(tasks.isManaged()).isFalse();
        assertThat(tasks.isFocusTraversable()).isFalse();

        tasks.getWorkers().add(running("Loading", "Loading orders…"));
        assertThat(tasks.isManaged()).isTrue();
    }

    @Test
    @DisplayName("Tells the latest task beside its progress, then how many others run")
    void tellsLatestTask() {
        BackgroundTasksSkin skin = shown();
        DrivenWorker first = running("Loading", "");
        DrivenWorker latest = running("Saving", "Saving SO-10042…");
        latest.progress.set(0.25);
        tasks.getWorkers().addAll(first, latest);

        Node summary = skin.getSummary();
        assertThat(((Label) summary.lookup(".label")).getText()).isEqualTo("Saving SO-10042…");
        assertThat(((ProgressBar) summary.lookup(".progress-bar")).getProgress()).isEqualTo(0.25);
        assertThat(((Label) summary.lookup(".background-tasks-others")).getText()).isEqualTo("+1");
        assertThat(skin.getSummary().getTooltip().getText()).isEqualTo("2 tasks running");
        assertThat(skin.getSummary().getAccessibleText()).isEqualTo("2 tasks running");

        latest.message.set("");
        assertThat(((Label) summary.lookup(".label")).getText()).isEqualTo("Saving");
    }

    @Test
    @DisplayName("Lets a task go once it succeeded, failed or was cancelled")
    void letsDoneTasksGo() {
        DrivenWorker succeeding = running("Loading", "");
        DrivenWorker failing = running("Saving", "");
        DrivenWorker cancelled = running("Exporting", "");
        tasks.getWorkers().addAll(succeeding, failing, cancelled);

        succeeding.state.set(Worker.State.SUCCEEDED);
        failing.state.set(Worker.State.FAILED);
        assertThat(tasks.getWorkers()).containsExactly(cancelled);
        cancelled.cancel();
        assertThat(tasks.getWorkers()).isEmpty();
        assertThat(tasks.isVisible()).isFalse();
    }

    @Test
    @DisplayName("Forgets a task the application removes")
    void forgetsTaskRemoved() {
        DrivenWorker worker = running("Loading", "");
        tasks.getWorkers().add(worker);
        tasks.getWorkers().remove(worker);
        tasks.getWorkers().add(running("Saving", ""));

        worker.state.set(Worker.State.SUCCEEDED);
        assertThat(tasks.getWorkers()).hasSize(1);
    }

    @Test
    @DisplayName("Lists every task in a popover, each beside a button cancelling it")
    void listsTasksInPopover() {
        BackgroundTasksSkin skin = shown();
        DrivenWorker loading = running("Loading", "Loading orders…");
        DrivenWorker saving = running("Saving", "");
        tasks.getWorkers().addAll(loading, saving);

        skin.getSummary().fire();
        assertThat(skin.getPopover().isShowing()).isTrue();
        Node rows = skin.getPopover().getContent();
        assertThat(rows.lookupAll(".background-task")).hasSize(2);
        assertThat(rows.lookupAll(".background-task-title")).extracting(node -> ((Label) node).getText())
                .containsExactly("Loading", "Saving");

        ((ButtonBase) rows.lookup(".background-task-cancel")).fire();
        assertThat(loading.getState()).isEqualTo(Worker.State.CANCELLED);
        assertThat(tasks.getWorkers()).containsExactly(saving);
        assertThat(rows.lookupAll(".background-task")).hasSize(1);

        saving.state.set(Worker.State.SUCCEEDED);
        assertThat(skin.getPopover().isShowing()).isFalse();
    }

    @Test
    @DisplayName("Lets a task done go once the popover listing it hid")
    void letsTasksDoneGoOncePopoverHid() throws InterruptedException {
        BackgroundTasksSkin skin = shown();
        DrivenWorker loading = running("Loading", "Loading orders…");
        tasks.getWorkers().addAll(loading, running("Saving", ""));
        skin.getSummary().fire();
        skin.getSummary().fire();
        assertThat(skin.getPopover().isShowing()).isFalse();

        WeakReference<DrivenWorker> done = new WeakReference<>(loading);
        loading.state.set(Worker.State.SUCCEEDED);
        loading = null;
        Object pulses = new Object();
        PauseTransition pause = new PauseTransition(Duration.millis(200));
        pause.setOnFinished(event -> Platform.exitNestedEventLoop(pulses, null));
        pause.play();
        Platform.enterNestedEventLoop(pulses);
        for (int attempt = 0; attempt < 20 && done.get() != null; attempt++) {
            System.gc();
            Thread.sleep(20);
        }
        assertThat(done.get()).isNull();

        skin.getSummary().fire();
        assertThat(skin.getPopover().getContent().lookupAll(".background-task-title"))
                .extracting(node -> ((Label) node).getText())
                .containsExactly("Saving");
    }
}
