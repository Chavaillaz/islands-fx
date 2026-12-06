package com.chavaillaz.javafx.islands.workbench;

import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIOException;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;
import java.util.stream.Stream;
import javafx.application.ColorScheme;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Tab;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Subscription;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.theme.ThemeManager;
import com.chavaillaz.javafx.islands.theme.ThemeMode;

@ExtendWith(JavaFxExtension.class)
@DisplayName("WorkbenchState")
class WorkbenchStateTest {

    private final MapStore store = new MapStore();
    private final ThemeManager themes =
            new ThemeManager(ThemeMode.SYSTEM, new SimpleObjectProperty<>(ColorScheme.LIGHT));
    private final Workbench workbench = new Workbench(false);
    private final ToolWindow records = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build();
    private final ToolWindow log = ToolWindow.builder("log", "Log", Icons.LIST, new StackPane())
            .anchor(ToolWindowAnchor.BOTTOM)
            .build();
    private final Stage stage = new Stage();

    WorkbenchStateTest() {
        workbench.getToolWindows().addAll(records, log);
        workbench.createScene(stage);
    }

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    @Test
    @DisplayName("Restores the theme, the tool windows and the bounds of the window saved")
    void restoresStateSaved() {
        store.values.putAll(Map.of(
                "theme", "DARK",
                "toolWindow.records.visible", "false",
                "toolWindow.records.width", "420",
                "toolWindow.log.height", "180",
                "window.x", "100",
                "window.y", "80",
                "window.width", "900",
                "window.height", "600"));
        new WorkbenchState(store).restore(stage, workbench, themes);

        assertThat(themes.getMode()).isEqualTo(ThemeMode.DARK);
        assertThat(records.isVisible()).isFalse();
        assertThat(records.getWidth()).isEqualTo(420);
        assertThat(log.isVisible()).isTrue();
        assertThat(log.getHeight()).isEqualTo(180);
        assertThat(stage.getX()).isEqualTo(100);
        assertThat(stage.getWidth()).isEqualTo(900);
        assertThat(stage.isMaximized()).isFalse();
    }

    @Test
    @DisplayName("Saves the state once the window hides, and when told, such as when the application stops")
    void savesStateOnHideAndWhenTold() {
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        themes.setMode(ThemeMode.LIGHT);
        log.setVisible(false);
        records.setWidth(380);
        stage.show();
        stage.setX(40);
        stage.setY(30);
        stage.setWidth(800);
        stage.setHeight(500);
        stage.hide();

        assertThat(store.values).containsEntry("theme", "LIGHT")
                .containsEntry("toolWindow.log.visible", "false")
                .containsEntry("toolWindow.records.width", "380.0")
                .containsEntry("window.x", "40.0")
                .containsEntry("window.width", "800.0")
                .containsEntry("window.maximized", "false");

        records.setWidth(400);
        state.save();
        assertThat(store.values).containsEntry("toolWindow.records.width", "400.0");
        assertThat(state.capture().toolWindow("records").width()).isEqualTo(400);
    }

    @Test
    @DisplayName("Keeps the bounds the window takes once no longer maximized, as the user resizes it from there")
    void keepsBoundsOnceNoLongerMaximized() {
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        stage.setX(40);
        stage.setY(30);
        stage.setWidth(800);
        stage.setHeight(500);

        stage.setMaximized(true);
        stage.setX(0);
        stage.setWidth(1200);
        stage.setMaximized(false);
        stage.setX(40);
        stage.setWidth(800);
        stage.setWidth(900);
        assertThat(state.capture().bounds()).isEqualTo(new Rectangle2D(40, 30, 900, 500));
    }

    @Test
    @DisplayName("Fits the window to its screen when saved larger, or mostly off it")
    void fitsWindowToScreen() {
        store.values.putAll(Map.of("window.x", "600", "window.y", "-50", "window.width", "1600",
                "window.height", "1200"));
        WorkbenchState larger = new WorkbenchState(store);
        larger.restore(stage, workbench, themes);
        assertThat(larger.capture().bounds()).isEqualTo(Screen.getPrimary().getVisualBounds());

        store.values.putAll(Map.of("window.x", "900", "window.y", "950", "window.width", "800",
                "window.height", "600"));
        Rectangle2D area = Screen.getPrimary().getVisualBounds();
        WorkbenchState offScreen = new WorkbenchState(store);
        offScreen.restore(stage, workbench, themes);
        assertThat(offScreen.capture().bounds())
                .isEqualTo(new Rectangle2D(area.getMaxX() - 800, area.getMaxY() - 600, 800, 600));
        assertThat(stage.getX()).isEqualTo(area.getMaxX() - 800);
        assertThat(stage.getHeight()).isEqualTo(600);
    }

    @Test
    @DisplayName("Fits bounds to the screen showing the most of them")
    void fitsBoundsToScreenShowingMost() {
        Rectangle2D left = new Rectangle2D(0, 0, 1000, 1000);
        Rectangle2D right = new Rectangle2D(1000, 25, 1920, 1055);

        assertThat(WorkbenchState.fit(new Rectangle2D(800, 0, 900, 600), List.of(left, right)))
                .isEqualTo(new Rectangle2D(1000, 25, 900, 600));
        assertThat(WorkbenchState.fit(new Rectangle2D(300, 100, 900, 600), List.of(left, right)))
                .isEqualTo(new Rectangle2D(100, 100, 900, 600));
        assertThat(WorkbenchState.fit(new Rectangle2D(-40, 200, 2400, 1400), List.of(left)))
                .isEqualTo(left);
    }

    @Test
    @DisplayName("Leaves as they are the parts it cannot read, and the bounds standing on no screen")
    void leavesUnreadablePartsAlone() {
        store.values.putAll(Map.of(
                "theme", "PURPLE",
                "toolWindow.records.width", "wide",
                "toolWindow.records.anchor", "TOP",
                "toolWindow.log.height", "Infinity",
                "toolWindow.log.visible", "maybe",
                "window.x", "-100000",
                "window.y", "-100000",
                "window.width", "900",
                "window.height", "600"));
        new WorkbenchState(store).restore(stage, workbench, themes);

        assertThat(themes.getMode()).isEqualTo(ThemeMode.SYSTEM);
        assertThat(records.getWidth()).isEqualTo(ToolWindow.DEFAULT_WIDTH);
        assertThat(records.getAnchor()).isEqualTo(ToolWindowAnchor.LEFT);
        assertThat(log.getHeight()).isEqualTo(ToolWindow.DEFAULT_HEIGHT);
        assertThat(log.isVisible()).isTrue();
        assertThat(stage.getX()).isNotEqualTo(-100_000);
    }

    @Test
    @DisplayName("Restores the side, the place and the share of each tool window the user moved")
    void restoresToolWindowsMoved() {
        ToolWindow structure = ToolWindow.builder("structure", "Structure", Icons.OBJECT, new StackPane()).build();
        workbench.getToolWindows().add(structure);
        store.values.putAll(Map.of(
                "toolWindow.log.order", "0",
                "toolWindow.log.anchor", "RIGHT",
                "toolWindow.structure.order", "1",
                "toolWindow.structure.weight", "2.5",
                "toolWindow.records.order", "2"));
        new WorkbenchState(store).restore(stage, workbench, themes);

        assertThat(workbench.getToolWindows()).containsExactly(log, structure, records);
        assertThat(log.getAnchor()).isEqualTo(ToolWindowAnchor.RIGHT);
        assertThat(structure.getWeight()).isEqualTo(2.5);
        assertThat(records.getWorkbench()).isSameAs(workbench);
    }

    @Test
    @DisplayName("Leaves to their binding the parts the application binds, restoring the others")
    void leavesBoundPartsToTheirBinding() {
        log.visibleProperty().bind(new SimpleBooleanProperty(true));
        themes.modeProperty().bind(new SimpleObjectProperty<>(ThemeMode.LIGHT));
        Action refresh = Action.builder("records.refresh", "Refresh").handler(() -> { }).build();
        refresh.acceleratorProperty().bind(new SimpleObjectProperty<>(keyCombination("F5")));
        workbench.getActionRegistry().getActions().add(refresh);
        EditorTab tab = new EditorTab("SO-10042");
        tab.pinnedProperty().bind(new SimpleBooleanProperty(false));
        store.values.putAll(Map.of(
                "theme", "DARK",
                "toolWindow.log.visible", "false",
                "toolWindow.log.height", "180",
                "shortcut.records.refresh", "Ctrl+R",
                "tab.0.id", "SO-10042",
                "tab.0.pinned", "true"));
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        ContentTabs tabs = new ContentTabs();
        state.restoreTabs(tabs, id -> tab);

        assertThat(log.isVisible()).isTrue();
        assertThat(log.getHeight()).isEqualTo(180);
        assertThat(themes.getMode()).isEqualTo(ThemeMode.LIGHT);
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination("F5"));
        assertThat(tabs.getTabs()).containsExactly(tab);
        assertThat(tab.isPinned()).isFalse();
    }

    @Test
    @DisplayName("Restores the sizes saved, whatever the tool windows showing beside before they are restored")
    void restoresSizesSaved() {
        ToolWindow structure = ToolWindow.builder("structure", "Structure", Icons.OBJECT, new StackPane()).build();
        structure.setVisible(false);
        workbench.getToolWindows().addFirst(structure);
        ToolWindow problems = ToolWindow.builder("problems", "Problems", Icons.WARNING, new StackPane())
                .anchor(ToolWindowAnchor.BOTTOM)
                .build();
        problems.setVisible(false);
        workbench.getToolWindows().add(1, problems);
        store.values.putAll(Map.of(
                "toolWindow.structure.visible", "true",
                "toolWindow.structure.width", "350",
                "toolWindow.records.visible", "false",
                "toolWindow.records.width", "250",
                "toolWindow.problems.visible", "true",
                "toolWindow.problems.height", "150",
                "toolWindow.log.visible", "false"));
        new WorkbenchState(store).restore(stage, workbench, themes);

        assertThat(structure.isVisible()).isTrue();
        assertThat(structure.getWidth()).isEqualTo(350);
        assertThat(records.isVisible()).isFalse();
        assertThat(records.getWidth()).isEqualTo(250);
        assertThat(problems.isVisible()).isTrue();
        assertThat(problems.getHeight()).isEqualTo(150);
    }

    @Test
    @DisplayName("Keeps the shortcuts the user changed, giving them back to their actions by identifier")
    void keepsShortcutsChanged() {
        Action refresh = Action.builder("records.refresh", "Refresh")
                .accelerator(keyCombination("Ctrl+R")).handler(() -> { }).build();
        Action save = Action.builder("records.save", "Save")
                .accelerator(keyCombination("Ctrl+S")).handler(() -> { }).build();
        workbench.getActionRegistry().getActions().addAll(refresh, save);
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        refresh.setAccelerator(keyCombination("F5"));
        save.setAccelerator(null);
        state.save();

        assertThat(store.values).containsEntry("shortcut.records.refresh", "F5")
                .containsEntry("shortcut.records.save", "")
                .doesNotContainKey("shortcut.workbench.searchActions");

        refresh.setAccelerator(refresh.getDefaultAccelerator());
        save.setAccelerator(save.getDefaultAccelerator());
        new WorkbenchState(store).restore(stage, workbench, themes);
        assertThat(refresh.getAccelerator()).isEqualTo(keyCombination("F5"));
        assertThat(save.getAccelerator()).isNull();
    }

    @Test
    @DisplayName("Opens again the tabs left open, pinned and selected as they were, leaving out those gone")
    void opensTabsAgain() {
        store.values.putAll(Map.of(
                "tab.0.id", "SO-10040",
                "tab.0.pinned", "true",
                "tab.1.id", "SO-10041",
                "tab.2.id", "SO-10042",
                "tab.2.selected", "true"));
        ContentTabs tabs = new ContentTabs();
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        state.restoreTabs(tabs, id -> id.equals("SO-10041") ? null : new EditorTab(id));

        assertThat(tabs.getTabs()).extracting(Tab::getId).containsExactly("SO-10040", "SO-10042");
        assertThat(tabs.getTabs().getFirst()).isInstanceOfSatisfying(EditorTab.class,
                tab -> assertThat(tab.isPinned()).isTrue());
        assertThat(tabs.getSelectionModel().getSelectedItem().getId()).isEqualTo("SO-10042");

        tabs.getTabs().add(new Tab("Untitled"));
        state.save();
        assertThat(state.capture().tabs()).extracting(WindowState.TabState::id).containsExactly("SO-10040", "SO-10042");
    }

    @Test
    @DisplayName("Opens again a tab the opener adds itself, such as one opening the items the user chooses, once")
    void opensTabsAddedByOpenerOnce() {
        store.values.putAll(Map.of("tab.0.id", "SO-10040", "tab.1.id", "SO-10042", "tab.1.selected", "true"));
        ContentTabs tabs = new ContentTabs();
        WorkbenchState state = new WorkbenchState(store);
        state.restoreTabs(tabs, id -> {
            Tab tab = new Tab(id);
            tab.setId(id);
            tabs.getTabs().add(tab);
            return tab;
        });

        assertThat(tabs.getTabs()).extracting(Tab::getId).containsExactly("SO-10040", "SO-10042");
        assertThat(tabs.getSelectionModel().getSelectedItem().getId()).isEqualTo("SO-10042");
    }

    @Test
    @DisplayName("Keeps what was saved of the parts it was not told of, such as a window saved without restoring it")
    void keepsStateNotRestored() {
        store.values.putAll(Map.of("theme", "DARK", "window.x", "10", "window.y", "20", "window.width", "800",
                "window.height", "600", "window.maximized", "true", "toolWindow.records.width", "420.0",
                "tab.0.id", "SO-10042"));
        new WorkbenchState(store).save();

        assertThat(store.values).containsEntry("theme", "DARK")
                .containsEntry("window.width", "800.0")
                .containsEntry("window.maximized", "true")
                .containsEntry("toolWindow.records.width", "420.0")
                .containsEntry("tab.0.id", "SO-10042");
    }

    @Test
    @DisplayName("Keeps what was saved of a tool window the window no longer holds")
    void keepsToolWindowsGone() {
        store.values.put("toolWindow.problems.visible", "true");
        WorkbenchState state = new WorkbenchState(store);
        state.restore(stage, workbench, themes);
        state.save();

        assertThat(store.values).containsEntry("toolWindow.problems.visible", "true")
                .containsEntry("toolWindow.records.order", "0");
    }

    @Test
    @DisplayName("Stops saving once unsubscribed, and logs rather than fails when the store cannot be read or written")
    void stopsSavingOnceUnsubscribed() {
        Subscription subscription = new WorkbenchState(store).restore(stage, workbench, themes);
        subscription.unsubscribe();
        stage.show();
        stage.hide();
        assertThat(store.values).isEmpty();

        store.failing = true;
        WorkbenchState failing = new WorkbenchState(store);
        assertThat(failing.load()).isSameAs(WindowState.EMPTY);
        assertThatNoException().isThrownBy(failing::save);
    }

    @Test
    @DisplayName("Writes its state as text values, read back the same")
    void writesStateAsValues() {
        WindowState state = new WindowState(new Rectangle2D(10, 20, 800, 600), true, ThemeMode.DARK,
                List.of(new WindowState.ToolWindowState("records", 0, ToolWindowAnchor.RIGHT, false, 320.0, 200.0,
                        1.5)),
                Map.of("records.refresh", keyCombination("F5"), "records.save", KeyCombination.NO_MATCH),
                List.of(new WindowState.TabState("SO-10042", true, true)));

        WindowState read = WindowState.fromValues(state.toValues());
        assertThat(read).isEqualTo(state);
        assertThat(state.toValues()).containsEntry("version", Integer.toString(WindowState.FORMAT));
        assertThat(WindowState.fromValues(Map.of())).isEqualTo(WindowState.EMPTY);
        assertThat(WindowState.fromValues(Map.of("window.x", "10", "window.y", "20", "window.width", "-1",
                "window.height", "600", "tab.x.id", "SO-1", "tab.99999999999.id", "SO-2", "shortcut.save",
                "Wrong+Key")))
                .satisfies(damaged -> {
                    assertThat(damaged.bounds()).isNull();
                    assertThat(damaged.tabs()).isEmpty();
                    assertThat(damaged.shortcuts()).isEmpty();
                });
    }

    @Test
    @DisplayName("Leaves out the values of a later format or of a version damaged, and reads those of no version")
    void readsValuesOfItsFormat() {
        Map<String, String> theme = Map.of("theme", "DARK", "window.maximized", "true");
        Map<String, String> later = new HashMap<>(theme);
        later.put("version", Integer.toString(WindowState.FORMAT + 1));
        Map<String, String> damaged = new HashMap<>(theme);
        damaged.put("version", "first");

        assertThat(WindowState.fromValues(later)).isEqualTo(WindowState.EMPTY);
        assertThat(WindowState.fromValues(damaged)).isEqualTo(WindowState.EMPTY);
        assertThat(WindowState.fromValues(theme).theme()).isEqualTo(ThemeMode.DARK);
    }

    @Test
    @DisplayName("Keeps the values in a node of its own among the preferences, leaving out those they refuse")
    void keepsValuesInPreferences() throws IOException {
        Preferences preferences = new MemoryPreferences();
        preferences.put("recent", "orders.csv");
        StateStore preferencesStore = StateStore.of(preferences);
        preferencesStore.write(Map.of("theme", "DARK", "window.maximized", "true"));
        preferencesStore.write(Map.of("theme", "LIGHT"));

        assertThat(preferencesStore.read()).containsExactly(Map.entry("theme", "LIGHT"));
        preferencesStore.write(Map.of("theme", "DARK", "shortcut." + "x".repeat(Preferences.MAX_KEY_LENGTH), "F5"));
        assertThat(preferencesStore.read()).containsExactly(Map.entry("theme", "DARK"));
        preferencesStore.write(Map.of("theme", "DARK", "tab.0.id", "SO-\u000010042"));
        assertThat(preferencesStore.read()).containsExactly(Map.entry("theme", "DARK"));
        assertThat(preferences.get("recent", null)).isEqualTo("orders.csv");
        assertThat(preferences.node(StateStore.PREFERENCES_NODE).get("theme", null)).isEqualTo("DARK");
        assertThatIOException().isThrownBy(() -> StateStore.of(MemoryPreferences.failingToFlush()).write(Map.of()));
    }

    @Test
    @DisplayName("Keeps the values in a file, replaced as a whole at each write, and tells a file damaged")
    void keepsValuesInFile(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("settings").resolve("window.properties");
        StateStore fileStore = StateStore.of(file);
        assertThat(fileStore.read()).isEmpty();

        fileStore.write(Map.of("theme", "DARK", "toolWindow.records.width", "420.0"));
        fileStore.write(Map.of("theme", "LIGHT", "tab.0.id", "SO-10042 ünicode"));
        assertThat(fileStore.read()).containsOnly(Map.entry("theme", "LIGHT"), Map.entry("tab.0.id",
                "SO-10042 ünicode"));
        try (Stream<Path> listed = Files.list(file.getParent())) {
            assertThat(listed).containsExactly(file);
        }

        Files.writeString(file, "theme=\\u00zz\n");
        assertThatIOException().isThrownBy(fileStore::read);
        assertThat(new WorkbenchState(fileStore).load()).isSameAs(WindowState.EMPTY);
    }

    /**
     * A store keeping its values in memory, failing on demand.
     */
    private static final class MapStore implements StateStore {

        private final Map<String, String> values = new HashMap<>();
        private boolean failing;

        @Override
        public Map<String, String> read() throws IOException {
            if (failing) {
                throw new IOException("The store cannot be read");
            }
            return Map.copyOf(values);
        }

        @Override
        public void write(Map<String, String> written) throws IOException {
            if (failing) {
                throw new IOException("The store cannot be written");
            }
            values.clear();
            values.putAll(written);
        }
    }
}
