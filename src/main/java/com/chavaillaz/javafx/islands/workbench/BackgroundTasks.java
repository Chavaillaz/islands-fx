package com.chavaillaz.javafx.islands.workbench;

import static javafx.collections.FXCollections.observableArrayList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.beans.value.WritableValue;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.css.StyleableProperty;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import javafx.util.Subscription;

/**
 * A widget of the status bar telling how the tasks the application runs in the background stand: the latest one
 * started, beside a bar of its progress, then how many others run. A click lists them all in a popover, each beside a
 * button cancelling it.
 * <p>
 * A task shows once added, and leaves once it succeeded, failed or was cancelled: the application tells of a failure
 * itself, such as by a notification. The widget takes no room while no task runs. It carries the style class
 * {@code background-tasks}, its popover {@code background-tasks-popover}, and the rows of the popover
 * {@code background-task}. The tasks are added and run on the JavaFX application thread, as a {@code Task} reports how
 * it stands.
 */
public final class BackgroundTasks extends Control {

    private final ObservableList<Worker<?>> workers = observableArrayList();
    private final Map<Worker<?>, Subscription> following = new HashMap<>();

    /**
     * Creates the widget of no task yet, taking no room.
     */
    public BackgroundTasks() {
        getStyleClass().add("background-tasks");
        // Takes no focus, as a label: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
        visibleProperty().bind(Bindings.isNotEmpty(workers));
        managedProperty().bind(visibleProperty());
        workers.addListener((ListChangeListener<Worker<?>>) change -> {
            while (change.next()) {
                change.getRemoved().stream()
                        .filter(worker -> !workers.contains(worker))
                        .forEach(this::forget);
                change.getAddedSubList().forEach(this::follow);
            }
        });
    }

    /**
     * Gives the tasks running in the background, such as a {@code Task} or a {@code Service} of JavaFX, each leaving
     * once done.
     *
     * @return the modifiable list of the tasks, from the first started to the latest
     */
    public ObservableList<Worker<?>> getWorkers() {
        return workers;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new BackgroundTasksSkin(this);
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }

    /**
     * Follows a task, removing it once done: later when done already, the list being still told of its addition.
     */
    private void follow(Worker<?> worker) {
        if (following.containsKey(worker)) {
            return;
        }
        if (isDone(worker.getState())) {
            Platform.runLater(() -> workers.remove(worker));
        }
        following.put(worker, worker.stateProperty().subscribe((previous, state) -> {
            if (isDone(state)) {
                workers.removeAll(List.of(worker));
            }
        }));
    }

    private void forget(Worker<?> worker) {
        Subscription subscription = following.remove(worker);
        if (subscription != null) {
            subscription.unsubscribe();
        }
    }

    private static boolean isDone(Worker.State state) {
        return state == Worker.State.SUCCEEDED || state == Worker.State.FAILED || state == Worker.State.CANCELLED;
    }
}
