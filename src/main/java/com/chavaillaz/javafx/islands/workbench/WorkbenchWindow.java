package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.joining;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Tab;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.internal.Texts;
import com.chavaillaz.javafx.islands.theme.ThemeManager;
import com.chavaillaz.javafx.islands.workbench.ContentTabs.SaveChoice;

/**
 * The main window of an application, showing a {@link Workbench}, wired in the order its parts need: the scene made
 * and themed before the window shows, the state the user left it in restored once the tool windows are docked, then
 * saved once the window hides, and the changes of the editor tabs asked about before the window closes.
 * <p>
 * It is built before the stage shows, the application then docking its tool windows and registering its actions, and
 * shows the stage last:
 * <pre>{@code
 * window = WorkbenchWindow.builder(stage, workbench, themes)
 *         .state(StateStore.of(Preferences.userNodeForPackage(App.class)))
 *         .tabs(tabs, this::openOrder)
 *         .build();
 * window.show();
 * }</pre>
 * It wires parts an application can use on their own instead: {@link Workbench#createScene(Stage)},
 * {@link ThemeManager#apply(Scene)} and {@link WorkbenchState}. {@code Platform.exit()} hides no window, so an
 * application leaving through it saves the state from {@code Application.stop()} with {@link #save()}, and its
 * {@link #getQuitAction() quit action} closes the window first.
 */
public final class WorkbenchWindow {

    private final Stage stage;
    private final Workbench workbench;
    private final ThemeManager themes;
    private final Scene scene;
    private final @Nullable WorkbenchState state;
    private final @Nullable ContentTabs tabs;
    private final @Nullable Function<String, @Nullable Tab> opener;
    private final Action quitAction;
    private Function<List<EditorTab>, SaveChoice> savePrompt = this::askToSave;
    private Runnable exit = Platform::exit;
    private boolean restored;

    private WorkbenchWindow(Builder builder) {
        stage = builder.stage;
        workbench = builder.workbench;
        themes = builder.themes;
        state = builder.store == null ? null : new WorkbenchState(builder.store);
        tabs = builder.tabs;
        opener = builder.opener;
        scene = workbench.createScene(stage);
        themes.apply(scene);
        stage.addEventHandler(WindowEvent.WINDOW_CLOSE_REQUEST, event -> {
            if (!mayClose()) {
                event.consume();
            }
        });
        quitAction = Action.builder("workbench.quit", Texts.get("window.quit"))
                .handler(this::quit)
                .build();
    }

    /**
     * Starts describing the main window of an application.
     *
     * @param stage     the stage, not shown yet, which the workbench becomes the scene of
     * @param workbench the workbench the window shows
     * @param themes    the manager of the themes, whose theme the window takes, the choice of the user restored: once
     *                  installed, the window follows its theme as it changes
     * @return the builder of the window
     */
    public static Builder builder(Stage stage, Workbench workbench, ThemeManager themes) {
        return new Builder(stage, workbench, themes);
    }

    /**
     * Gives the stage of the window.
     *
     * @return the stage
     */
    public Stage getStage() {
        return stage;
    }

    /**
     * Gives the workbench the window shows.
     *
     * @return the workbench
     */
    public Workbench getWorkbench() {
        return workbench;
    }

    /**
     * Gives the scene of the window, made and themed when the window was built, such as to add the stylesheets of the
     * application before it shows.
     *
     * @return the scene, whose root is the workbench
     */
    public Scene getScene() {
        return scene;
    }

    /**
     * Gives the state of the window, which it restores and saves.
     *
     * @return the state, or {@code null} when the window was given no store to keep it in
     */
    public @Nullable WorkbenchState getState() {
        return state;
    }

    /**
     * Shows the window, the first time as the user left it: its bounds, the theme chosen, its tool windows, the
     * shortcuts changed and the tabs open. It is called once the tool windows are docked and the actions registered.
     */
    public void show() {
        if (!restored && state != null) {
            state.restore(stage, workbench, themes);
            if (tabs != null && opener != null) {
                state.restoreTabs(tabs, opener);
            }
            // The theme the user chose, which the manager applies once installed
            themes.apply(scene);
        }
        restored = true;
        stage.show();
    }

    /**
     * Closes the window as its close button does: the user is asked first about the changes of the editor tabs, and
     * the close request handlers of the application can keep it open as well.
     *
     * @return {@code true} when the window closed, or was not showing
     */
    public boolean close() {
        if (stage.isShowing()) {
            Event.fireEvent(stage, new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST));
        }
        return !stage.isShowing();
    }

    /**
     * Saves the state of the window as it stands, such as from {@code Application.stop()}.
     */
    public void save() {
        if (state != null) {
            state.save();
        }
    }

    /**
     * Gives the action quitting the application, such as for a menu: it closes the window as {@link #close()} does,
     * then leaves the application through {@code Platform.exit()} unless the window stayed open.
     *
     * @return the action, without shortcut
     */
    public Action getQuitAction() {
        return quitAction;
    }

    /**
     * Replaces the question asked before closing the window, for the tests to answer it.
     */
    void setSavePrompt(Function<List<EditorTab>, SaveChoice> savePrompt) {
        this.savePrompt = savePrompt;
    }

    /**
     * Replaces the way the application is left, for the tests to stay.
     */
    void setExit(Runnable exit) {
        this.exit = exit;
    }

    private void quit() {
        if (close()) {
            exit.run();
        }
    }

    /**
     * Asks whether to save the changes of the editor tabs before the window closes, saving them when told to.
     *
     * @return {@code true} when the window can close: no tab holds changes, or they were saved or left out
     */
    private boolean mayClose() {
        if (tabs == null) {
            return true;
        }
        List<EditorTab> modified = tabs.getTabs().stream()
                .filter(EditorTab.class::isInstance)
                .map(EditorTab.class::cast)
                .filter(EditorTab::isModified)
                .toList();
        if (modified.isEmpty()) {
            return true;
        }
        return switch (savePrompt.apply(modified)) {
            // A tab failing to save keeps the window open, the tabs after it left unsaved
            case SAVE -> modified.stream().allMatch(ContentTabs::save);
            case DISCARD -> true;
            case CANCEL -> false;
        };
    }

    private SaveChoice askToSave(List<EditorTab> modified) {
        ButtonType save = new ButtonType(Texts.get("tabs.save"), ButtonData.YES);
        ButtonType discard = new ButtonType(Texts.get("tabs.discard"), ButtonData.NO);
        ButtonType cancel = new ButtonType(Texts.get("cancel"), ButtonData.CANCEL_CLOSE);
        // Without a saver for each tab, the user chooses between losing the changes and keeping the window open
        ButtonType[] choices = modified.stream().allMatch(tab -> tab.getSaver() != null)
                ? new ButtonType[] {save, discard, cancel}
                : new ButtonType[] {discard, cancel};
        String titles = modified.size() == 1 ? "" : modified.stream()
                .map(Tab::getText)
                .collect(joining("\n", "", "\n\n"));
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, titles + Texts.get("tabs.unsaved"), choices);
        alert.setHeaderText(Texts.format("window.saveChanges", modified.size(), modified.getFirst().getText()));
        alert.initOwner(stage);
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isEmpty() || answer.get() == cancel) {
            return SaveChoice.CANCEL;
        }
        return answer.get() == save ? SaveChoice.SAVE : SaveChoice.DISCARD;
    }

    /**
     * Describes the main window of an application, step by step, before {@link #build() building} it.
     */
    public static final class Builder {

        private final Stage stage;
        private final Workbench workbench;
        private final ThemeManager themes;
        private @Nullable StateStore store;
        private @Nullable ContentTabs tabs;
        private @Nullable Function<String, @Nullable Tab> opener;

        private Builder(Stage stage, Workbench workbench, ThemeManager themes) {
            this.stage = requireNonNull(stage, "stage");
            this.workbench = requireNonNull(workbench, "workbench");
            this.themes = requireNonNull(themes, "themes");
        }

        /**
         * Keeps the state of the window in a store, restored when the window first shows and saved once it hides.
         *
         * @param store the store, such as the preferences of the user
         * @return this builder
         */
        public Builder state(StateStore store) {
            this.store = requireNonNull(store, "store");
            return this;
        }

        /**
         * Asks, before the window closes, whether to save the changes of the editor tabs of the content.
         *
         * @param tabs the tabs of the content
         * @return this builder
         */
        public Builder tabs(ContentTabs tabs) {
            this.tabs = requireNonNull(tabs, "tabs");
            return this;
        }

        /**
         * Asks, before the window closes, whether to save the changes of the editor tabs of the content, and opens
         * again the tabs the user left open when the window first shows, as {@link WorkbenchState#restoreTabs} does,
         * once given a {@link #state(StateStore) store}.
         *
         * @param tabs   the tabs of the content
         * @param opener opens the tab of an identifier, or gives {@code null} when the item is gone
         * @return this builder
         */
        public Builder tabs(ContentTabs tabs, Function<String, @Nullable Tab> opener) {
            this.tabs = requireNonNull(tabs, "tabs");
            this.opener = requireNonNull(opener, "opener");
            return this;
        }

        /**
         * Builds the window described: the workbench becomes the scene of the stage, in the theme chosen, the stage
         * staying hidden until {@link WorkbenchWindow#show() shown}.
         *
         * @return the window
         */
        public WorkbenchWindow build() {
            return new WorkbenchWindow(this);
        }
    }
}
