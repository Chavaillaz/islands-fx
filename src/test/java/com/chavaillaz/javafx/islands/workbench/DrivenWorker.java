package com.chavaillaz.javafx.islands.workbench;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.concurrent.Worker;

/**
 * A worker going through the states the test sets, rather than those a task sets later on the JavaFX thread.
 */
final class DrivenWorker implements Worker<Void> {

    final ObjectProperty<State> state = new SimpleObjectProperty<>(this, "state", State.READY);
    private final ObjectProperty<Void> value = new SimpleObjectProperty<>(this, "value");
    final ObjectProperty<Throwable> exception = new SimpleObjectProperty<>(this, "exception");
    final DoubleProperty progress = new SimpleDoubleProperty(this, "progress", -1);
    private final BooleanProperty running = new SimpleBooleanProperty(this, "running");
    final StringProperty message = new SimpleStringProperty(this, "message", "");
    final StringProperty title = new SimpleStringProperty(this, "title", "");

    @Override
    public State getState() {
        return state.get();
    }

    @Override
    public ReadOnlyObjectProperty<State> stateProperty() {
        return state;
    }

    @Override
    public Void getValue() {
        return value.get();
    }

    @Override
    public ReadOnlyObjectProperty<Void> valueProperty() {
        return value;
    }

    @Override
    public Throwable getException() {
        return exception.get();
    }

    @Override
    public ReadOnlyObjectProperty<Throwable> exceptionProperty() {
        return exception;
    }

    @Override
    public double getWorkDone() {
        return -1;
    }

    @Override
    public ReadOnlyDoubleProperty workDoneProperty() {
        return progress;
    }

    @Override
    public double getTotalWork() {
        return -1;
    }

    @Override
    public ReadOnlyDoubleProperty totalWorkProperty() {
        return progress;
    }

    @Override
    public double getProgress() {
        return progress.get();
    }

    @Override
    public ReadOnlyDoubleProperty progressProperty() {
        return progress;
    }

    @Override
    public boolean isRunning() {
        return running.get();
    }

    @Override
    public ReadOnlyBooleanProperty runningProperty() {
        return running;
    }

    @Override
    public String getMessage() {
        return message.get();
    }

    @Override
    public ReadOnlyStringProperty messageProperty() {
        return message;
    }

    @Override
    public String getTitle() {
        return title.get();
    }

    @Override
    public ReadOnlyStringProperty titleProperty() {
        return title;
    }

    @Override
    public boolean cancel() {
        state.set(State.CANCELLED);
        return true;
    }
}
