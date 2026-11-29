package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.prefs.Preferences;
import javafx.application.ColorScheme;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.theme.Theme;
import com.chavaillaz.javafx.islands.theme.ThemeManager;
import com.chavaillaz.javafx.islands.theme.ThemeMode;
import com.chavaillaz.javafx.islands.workbench.ContentTabs.SaveChoice;

@ExtendWith(JavaFxExtension.class)
@DisplayName("WorkbenchWindow")
class WorkbenchWindowTest {

    private final ThemeManager themes =
            new ThemeManager(ThemeMode.SYSTEM, new SimpleObjectProperty<>(ColorScheme.LIGHT));
    private final Preferences preferences = new MemoryPreferences();
    private final List<Stage> stages = new ArrayList<>();
    private final AtomicInteger saved = new AtomicInteger();

    @AfterEach
    void hideStages() {
        stages.forEach(Stage::hide);
    }

    private Stage stage() {
        Stage stage = new Stage();
        stages.add(stage);
        return stage;
    }

    private EditorTab modified(String title, @Nullable BooleanSupplier saver) {
        EditorTab tab = new EditorTab(title, new StackPane());
        tab.setModified(true);
        tab.setSaver(saver);
        return tab;
    }

    private boolean save() {
        saved.incrementAndGet();
        return true;
    }

    /**
     * Answers the dialog showing, telling what it asked: its header, its text and the choices it offered.
     */
    private static void answer(ButtonData choice, List<String> asked) {
        DialogPane pane = Window.getWindows().stream()
                .map(Window::getScene)
                .filter(Objects::nonNull)
                .map(Scene::getRoot)
                .map(root -> root.lookup(".dialog-pane"))
                .filter(DialogPane.class::isInstance)
                .map(DialogPane.class::cast)
                .findFirst()
                .orElseThrow();
        asked.add(pane.getHeaderText());
        asked.add(pane.getContentText());
        pane.getButtonTypes().forEach(type -> asked.add(type.getButtonData().name()));
        ButtonType answer = pane.getButtonTypes().stream()
                .filter(type -> type.getButtonData() == choice)
                .findFirst()
                .orElseThrow();
        ((Button) pane.lookupButton(answer)).fire();
    }

    @Test
    @DisplayName("Makes the workbench the scene of the stage in the theme chosen, showing it as the user left it")
    void showsAsUserLeftIt() {
        Preferences values = preferences.node(StateStore.PREFERENCES_NODE);
        values.put("theme", "DARK");
        values.put("toolWindow.log.visible", "false");
        Stage stage = stage();
        Workbench workbench = new Workbench(false);
        ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, new StackPane()).build();
        WorkbenchWindow window = WorkbenchWindow.builder(stage, workbench, themes)
                .state(StateStore.of(preferences))
                .build();
        workbench.getToolWindows().add(log);

        assertThat(window.getStage()).isSameAs(stage);
        assertThat(window.getWorkbench()).isSameAs(workbench);
        assertThat(stage.getScene()).isSameAs(window.getScene());
        assertThat(window.getScene().getRoot()).isSameAs(workbench);
        assertThat(stage.getStyle()).isEqualTo(StageStyle.EXTENDED);
        assertThat(window.getScene().getStylesheets()).containsAll(Theme.LIGHT.stylesheets());
        assertThat(stage.isShowing()).isFalse();
        assertThat(log.isVisible()).isTrue();

        window.show();
        assertThat(stage.isShowing()).isTrue();
        assertThat(log.isVisible()).isFalse();
        assertThat(themes.getMode()).isEqualTo(ThemeMode.DARK);
        assertThat(window.getScene().getStylesheets()).containsAll(Theme.DARK.stylesheets());

        log.setVisible(true);
        stage.hide();
        assertThat(values.get("toolWindow.log.visible", null)).isEqualTo("true");
        log.setVisible(false);
        window.save();
        assertThat(values.get("toolWindow.log.visible", null)).isEqualTo("false");
    }

    @Test
    @DisplayName("Opens again the tabs the user left open once it shows, as it did when the window last hid")
    void opensTabsLeftOpen() {
        ContentTabs tabs = new ContentTabs(new Tab("SO-10042"), new Tab("SO-10043"));
        tabs.getTabs().forEach(tab -> tab.setId(tab.getText()));
        tabs.getSelectionModel().selectLast();
        Stage first = stage();
        WorkbenchWindow before = WorkbenchWindow.builder(first, new Workbench(false), themes)
                .state(StateStore.of(preferences))
                .tabs(tabs, Tab::new)
                .build();
        before.show();
        first.hide();

        ContentTabs reopened = new ContentTabs();
        List<String> opened = new ArrayList<>();
        WorkbenchWindow after = WorkbenchWindow.builder(stage(), new Workbench(false), themes)
                .state(StateStore.of(preferences))
                .tabs(reopened, id -> {
                    opened.add(id);
                    return new Tab(id);
                })
                .build();
        assertThat(opened).isEmpty();
        after.show();
        assertThat(opened).containsExactly("SO-10042", "SO-10043");
        assertThat(reopened.getSelectionModel().getSelectedItem().getText()).isEqualTo("SO-10043");
        after.getStage().hide();
        after.show();
        assertThat(opened).hasSize(2);
    }

    @Test
    @DisplayName("Asks once about the changes of the editor tabs before closing, staying open as told")
    void asksAboutChangesBeforeClosing() {
        EditorTab unchanged = new EditorTab("SO-10041", new StackPane());
        EditorTab first = modified("SO-10042", this::save);
        EditorTab second = modified("SO-10043", () -> false);
        ContentTabs tabs = new ContentTabs(unchanged, first, second, new Tab("Customers"));
        Stage stage = stage();
        WorkbenchWindow window = WorkbenchWindow.builder(stage, new Workbench(false), themes).tabs(tabs).build();
        List<List<EditorTab>> asked = new ArrayList<>();
        window.show();

        window.setSavePrompt(modified -> {
            asked.add(modified);
            return SaveChoice.CANCEL;
        });
        assertThat(window.close()).isFalse();
        assertThat(asked).singleElement().satisfies(modified -> assertThat(modified).containsExactly(first, second));

        window.setSavePrompt(modified -> SaveChoice.SAVE);
        assertThat(window.close()).isFalse();
        assertThat(saved.get()).isEqualTo(1);
        assertThat(stage.isShowing()).isTrue();

        window.setSavePrompt(modified -> SaveChoice.DISCARD);
        assertThat(window.close()).isTrue();
        assertThat(stage.isShowing()).isFalse();
        assertThat(tabs.getTabs()).hasSize(4);
        assertThat(window.close()).isTrue();
    }

    @Test
    @DisplayName("Asks in a dialog naming the tabs, offering to save their changes when each tab can")
    void asksInDialog() {
        EditorTab first = modified("SO-10042", this::save);
        EditorTab second = modified("SO-10043", null);
        ContentTabs tabs = new ContentTabs(first, second);
        Stage stage = stage();
        WorkbenchWindow window = WorkbenchWindow.builder(stage, new Workbench(false), themes).tabs(tabs).build();
        window.show();

        List<String> asked = new ArrayList<>();
        Platform.runLater(() -> answer(ButtonData.CANCEL_CLOSE, asked));
        assertThat(window.close()).isFalse();
        assertThat(asked).containsExactly("Save the changes to 2 tabs?",
                "SO-10042\nSO-10043\n\nYour changes are lost unless you save them.", "NO", "CANCEL_CLOSE");

        asked.clear();
        tabs.getTabs().remove(second);
        Platform.runLater(() -> answer(ButtonData.YES, asked));
        assertThat(window.close()).isTrue();
        assertThat(asked).containsExactly("Save the changes to SO-10042?",
                "Your changes are lost unless you save them.", "YES", "NO", "CANCEL_CLOSE");
        assertThat(saved.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Quits once the window closed, without asking while no tab holds changes")
    void quitsOnceClosed() {
        EditorTab tab = new EditorTab("SO-10042", new StackPane());
        Stage stage = stage();
        WorkbenchWindow window = WorkbenchWindow.builder(stage, new Workbench(false), themes)
                .tabs(new ContentTabs(tab))
                .build();
        AtomicInteger exits = new AtomicInteger();
        window.setExit(exits::incrementAndGet);
        window.setSavePrompt(modified -> SaveChoice.CANCEL);
        window.show();

        tab.setModified(true);
        window.getQuitAction().perform();
        assertThat(stage.isShowing()).isTrue();
        assertThat(exits.get()).isZero();

        tab.setModified(false);
        window.getQuitAction().perform();
        assertThat(stage.isShowing()).isFalse();
        assertThat(exits.get()).isEqualTo(1);
        assertThat(window.getQuitAction().getText()).isEqualTo("Quit");
        assertThat(window.getQuitAction().getAccelerator()).isNull();
    }

    @Test
    @DisplayName("Keeps no state without a store, closing without asking without tabs")
    void keepsNoStateWithoutStore() {
        Stage stage = stage();
        WorkbenchWindow window = WorkbenchWindow.builder(stage, new Workbench(false), themes).build();
        window.show();
        window.save();

        assertThat(window.getState()).isNull();
        assertThat(window.close()).isTrue();
        assertThatNullPointerException().isThrownBy(() -> WorkbenchWindow.builder(stage(), null, themes));
    }
}
