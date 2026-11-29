package com.chavaillaz.javafx.islands.workbench;

import static javafx.beans.binding.Bindings.createStringBinding;

import java.util.List;
import javafx.beans.binding.StringBinding;
import javafx.concurrent.Worker;
import javafx.geometry.Pos;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.control.Popover;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.FillingSkin;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The skin of {@link BackgroundTasks}: a flat button showing the progress and the text of the latest task, then how
 * many others run, which opens the popover listing every task.
 */
final class BackgroundTasksSkin extends FillingSkin<BackgroundTasks> {

    /** The gap between the parts of the button and of a row, in pixels. */
    static final double SPACING = 6;

    /** The width of the bar of progress in the status bar, in pixels. */
    static final double SUMMARY_PROGRESS_WIDTH = 80;

    /** The width of the popover listing the tasks, in pixels. */
    static final double POPOVER_WIDTH = 320;

    private final ProgressBar progress = new ProgressBar();
    private final Label text = new Label();
    private final Label others = new Label();
    private final Button summary = new Button();
    private final VBox rows = new VBox(SPACING * 2);
    private final Popover popover = new Popover();

    BackgroundTasksSkin(BackgroundTasks tasks) {
        super(tasks);
        progress.setPrefWidth(SUMMARY_PROGRESS_WIDTH);
        text.setMnemonicParsing(false);
        others.getStyleClass().add("background-tasks-others");
        HBox content = new HBox(SPACING, progress, text, others);
        content.setAlignment(Pos.CENTER_LEFT);
        summary.setGraphic(content);
        summary.getStyleClass().setAll("action-button", "background-tasks-summary");
        summary.setFocusTraversable(false);
        summary.setTooltip(new Tooltip());
        summary.setOnAction(event -> {
            if (popover.isShowing()) {
                popover.hide();
            } else {
                popover.setContent(rows);
                popover.show(summary);
            }
        });
        // The rows stand in the popover while it shows only: a hidden window keeps the nodes removed from it, which
        // would keep the tasks done of the rows replaced
        popover.setOnHidden(event -> popover.setContent(null));
        rows.setPrefWidth(POPOVER_WIDTH);
        popover.getStyleClass().add("background-tasks-popover");
        popover.setTitle(Texts.get("tasks.title"));
        popover.setSide(Side.TOP);
        registerListChangeListener(tasks.getWorkers(), change -> showTasks());
    }

    @Override
    public void install() {
        showTasks();
        getChildren().setAll(summary);
    }

    @Override
    protected Node node() {
        return summary;
    }

    @Override
    public void dispose() {
        popover.hide();
        unbindSummary();
        rows.getChildren().clear();
        getChildren().remove(summary);
        super.dispose();
    }

    /**
     * Gives the popover listing the tasks, for the tests to look into.
     */
    Popover getPopover() {
        return popover;
    }

    /**
     * Gives the button opening the popover, for the tests to click it.
     */
    Button getSummary() {
        return summary;
    }

    private void showTasks() {
        List<Worker<?>> workers = getSkinnable().getWorkers();
        unbindSummary();
        if (workers.isEmpty()) {
            popover.hide();
            rows.getChildren().clear();
            return;
        }
        Worker<?> latest = workers.getLast();
        progress.progressProperty().bind(latest.progressProperty());
        text.textProperty().bind(describe(latest));
        others.setText(workers.size() > 1 ? "+" + (workers.size() - 1) : "");
        others.setVisible(workers.size() > 1);
        others.setManaged(others.isVisible());
        // Told in the tooltip, and to the screen readers, the button showing a bar and labels rather than a text
        String running = Texts.format("tasks.running", workers.size());
        summary.getTooltip().setText(running);
        summary.setAccessibleText(running);
        rows.getChildren().setAll(workers.stream().map(BackgroundTasksSkin::row).toList());
    }

    private void unbindSummary() {
        progress.progressProperty().unbind();
        text.textProperty().unbind();
    }

    /**
     * Gives the row of a task in the popover: its title and the button cancelling it, its message, then its progress.
     */
    private static Node row(Worker<?> worker) {
        Label title = new Label();
        title.getStyleClass().add("background-task-title");
        title.setMnemonicParsing(false);
        title.textProperty().bind(createStringBinding(
                () -> hasTitle(worker) ? worker.getTitle() : worker.getMessage(),
                worker.titleProperty(), worker.messageProperty()));
        Label message = new Label();
        message.getStyleClass().add("background-task-message");
        message.setMnemonicParsing(false);
        message.setWrapText(true);
        message.textProperty().bind(createStringBinding(
                () -> hasTitle(worker) ? worker.getMessage() : "",
                worker.titleProperty(), worker.messageProperty()));
        message.visibleProperty().bind(message.textProperty().isNotEmpty());
        message.managedProperty().bind(message.visibleProperty());
        Button cancel = new Button(Texts.get("cancel"));
        ActionButtons.decorate(cancel, Icons.CLOSE);
        cancel.getStyleClass().add("background-task-cancel");
        cancel.setOnAction(event -> worker.cancel());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(SPACING, title, spacer, cancel);
        header.setAlignment(Pos.CENTER_LEFT);
        ProgressBar bar = new ProgressBar();
        bar.setMaxWidth(Double.MAX_VALUE);
        bar.progressProperty().bind(worker.progressProperty());
        VBox row = new VBox(2, header, message, bar);
        row.getStyleClass().add("background-task");
        return row;
    }

    /**
     * Gives what the summary tells of a task: its message, or its title while it has none.
     */
    private static StringBinding describe(Worker<?> worker) {
        return createStringBinding(
                () -> isEmpty(worker.getMessage()) ? worker.getTitle() : worker.getMessage(),
                worker.messageProperty(), worker.titleProperty());
    }

    private static boolean hasTitle(Worker<?> worker) {
        return !isEmpty(worker.getTitle());
    }

    private static boolean isEmpty(@Nullable String text) {
        return text == null || text.isEmpty();
    }
}
