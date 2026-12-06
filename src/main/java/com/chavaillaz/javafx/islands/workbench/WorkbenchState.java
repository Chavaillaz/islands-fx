package com.chavaillaz.javafx.islands.workbench;

import static java.util.Comparator.comparing;
import static java.util.Comparator.comparingDouble;
import static java.util.Objects.requireNonNull;

import java.io.IOException;
import java.lang.System.Logger.Level;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javafx.beans.InvalidationListener;
import javafx.beans.property.Property;
import javafx.event.EventHandler;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Tab;
import javafx.scene.input.KeyCombination;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.theme.ThemeManager;

/**
 * Keeps how the user left the main window from one run to the next, in a {@link StateStore}: its bounds, whether it
 * was maximized, the theme chosen, the side, place, sizes and visibility of each tool window, the shortcuts the user
 * changed, and the tabs open.
 * <p>
 * The window is {@link #restore(Stage, Workbench, ThemeManager) restored} before it shows. It is saved once it hides,
 * and by {@link #save()}, which an application calls from {@code Application.stop()}, since {@code Platform.exit()}
 * hides no window. The bounds saved are those of the window neither maximized, iconified nor in full screen. They are
 * restored within the screen showing the most of them, shrunk to it when larger, and left out when no screen shows
 * them any more. What was saved of a tool window or an action the window no longer holds is kept for the next run,
 * and a part the application binds, such as the visibility of a tool window, is left to its binding. A store that
 * cannot be read or written is logged rather than failing.
 */
public final class WorkbenchState {

    private static final System.Logger LOGGER = System.getLogger(WorkbenchState.class.getName());

    private final StateStore store;
    private WindowState state = WindowState.EMPTY;
    private boolean loaded;
    private @Nullable Stage stage;
    private @Nullable Workbench workbench;
    private @Nullable ThemeManager themes;
    private @Nullable ContentTabs tabs;
    private @Nullable Rectangle2D normalBounds;

    /**
     * Creates the state kept in a store.
     *
     * @param store the store, such as {@code StateStore.of(Preferences.userNodeForPackage(App.class))}
     */
    public WorkbenchState(StateStore store) {
        this.store = requireNonNull(store, "store");
    }

    /**
     * Reads the state kept in the store.
     *
     * @return the state, the one of a window never saved when the store cannot be read
     */
    public WindowState load() {
        loaded = true;
        try {
            state = WindowState.fromValues(store.read());
        } catch (IOException failure) {
            LOGGER.log(Level.WARNING, "Could not read the state of the window", failure);
            state = WindowState.EMPTY;
        }
        return state;
    }

    /**
     * Restores the window as the user left it, then saves it once it hides. It is called once the tool windows are
     * docked, before the window shows.
     *
     * @param stage     the window
     * @param workbench the workbench it shows, whose tool windows and shortcuts are restored
     * @param themes    the manager of the themes, whose choice is restored
     * @return the subscription, which stops saving the window once it hides when unsubscribed
     */
    public Subscription restore(Stage stage, Workbench workbench, ThemeManager themes) {
        this.stage = stage;
        this.workbench = workbench;
        this.themes = themes;
        WindowState saved = load();
        restore(themes.modeProperty(), saved.theme());
        restoreToolWindows(saved);
        restoreShortcuts(saved);
        restoreBounds(saved);
        InvalidationListener rememberBounds = observable -> rememberBounds();
        stage.xProperty().addListener(rememberBounds);
        stage.yProperty().addListener(rememberBounds);
        stage.widthProperty().addListener(rememberBounds);
        stage.heightProperty().addListener(rememberBounds);
        EventHandler<WindowEvent> onHidden = event -> save();
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, onHidden);
        return () -> {
            stage.xProperty().removeListener(rememberBounds);
            stage.yProperty().removeListener(rememberBounds);
            stage.widthProperty().removeListener(rememberBounds);
            stage.heightProperty().removeListener(rememberBounds);
            stage.removeEventHandler(WindowEvent.WINDOW_HIDDEN, onHidden);
        };
    }

    /**
     * Opens again the tabs the user left open, in their order, selected as they were and pinned for an
     * {@link EditorTab}, then saves them along with the window. A tab is kept through its identifier
     * ({@link Tab#getId()}), which the opener opens again: a tab without identifier is left out, and so is one the
     * opener no longer opens.
     *
     * @param contentTabs the tabs of the content, into which the tabs open again
     * @param opener      opens the tab of an identifier, added unless the opener added it already, or gives
     *                    {@code null} when the item is gone
     */
    public void restoreTabs(ContentTabs contentTabs, Function<String, @Nullable Tab> opener) {
        tabs = contentTabs;
        if (!loaded) {
            load();
        }
        Tab selected = null;
        for (WindowState.TabState saved : state.tabs()) {
            Tab tab = opener.apply(saved.id());
            if (tab == null) {
                continue;
            }
            if (tab.getId() == null) {
                tab.setId(saved.id());
            }
            if (!contentTabs.getTabs().contains(tab)) {
                contentTabs.getTabs().add(tab);
            }
            if (tab instanceof EditorTab editor) {
                restore(editor.pinnedProperty(), saved.pinned());
            }
            if (saved.selected()) {
                selected = tab;
            }
        }
        if (selected != null) {
            contentTabs.getSelectionModel().select(selected);
        }
    }

    /**
     * Saves the window as it stands, such as from {@code Application.stop()}: a part the state was not told of, such as
     * a window it did not restore, keeps what was saved of it.
     */
    public void save() {
        WindowState captured = capture();
        try {
            store.write(captured.toValues());
            state = captured;
        } catch (IOException failure) {
            LOGGER.log(Level.WARNING, "Could not save the state of the window", failure);
        }
    }

    /**
     * Gives the state of the window as it stands, what was saved kept for the parts the state was not told of, and for
     * the tool windows and actions the window does not hold any more.
     *
     * @return the state
     */
    public WindowState capture() {
        if (!loaded) {
            load();
        }
        Rectangle2D bounds = normalBounds;
        if (bounds == null && stage != null) {
            bounds = bounds(stage);
        }
        return new WindowState(bounds == null ? state.bounds() : bounds,
                stage == null ? state.maximized() : stage.isMaximized(),
                themes == null ? state.theme() : themes.getMode(), captureToolWindows(), captureShortcuts(),
                captureTabs());
    }

    private List<WindowState.ToolWindowState> captureToolWindows() {
        Map<String, WindowState.ToolWindowState> captured = new LinkedHashMap<>();
        if (workbench != null) {
            List<ToolWindow> toolWindows = workbench.getToolWindows();
            for (int index = 0; index < toolWindows.size(); index++) {
                ToolWindow toolWindow = toolWindows.get(index);
                captured.put(toolWindow.getId(), new WindowState.ToolWindowState(toolWindow.getId(), index,
                        toolWindow.getAnchor(), toolWindow.isVisible(), toolWindow.getWidth(),
                        toolWindow.getHeight(), toolWindow.getWeight()));
            }
        }
        state.toolWindows().forEach(saved -> captured.putIfAbsent(saved.id(), saved));
        return List.copyOf(captured.values());
    }

    private Map<String, KeyCombination> captureShortcuts() {
        Map<String, KeyCombination> shortcuts = new LinkedHashMap<>(state.shortcuts());
        if (workbench != null) {
            for (Action action : workbench.getActionRegistry().getKnownActions()) {
                KeyCombination shortcut = action.getAccelerator();
                if (Objects.equals(shortcut, action.getDefaultAccelerator())) {
                    shortcuts.remove(action.getId());
                } else {
                    shortcuts.put(action.getId(), shortcut == null ? KeyCombination.NO_MATCH : shortcut);
                }
            }
        }
        return shortcuts;
    }

    private List<WindowState.TabState> captureTabs() {
        if (tabs == null) {
            return state.tabs();
        }
        List<WindowState.TabState> captured = new ArrayList<>();
        for (Tab tab : tabs.getTabs()) {
            if (tab.getId() != null && !tab.getId().isEmpty()) {
                captured.add(new WindowState.TabState(tab.getId(), ContentTabs.isPinned(tab), tab.isSelected()));
            }
        }
        return captured;
    }

    /**
     * Restores each tool window saved: its side and whether it showed, then its sizes, then the order of all of them,
     * those of which nothing was saved after the others.
     */
    private void restoreToolWindows(WindowState saved) {
        if (workbench == null) {
            return;
        }
        // A tool window shown or moved takes the size of another one showing on its side, not restored yet
        for (ToolWindow toolWindow : workbench.getToolWindows()) {
            WindowState.ToolWindowState each = saved.toolWindow(toolWindow.getId());
            if (each != null) {
                restore(toolWindow.anchorProperty(), each.anchor());
                restore(toolWindow.visibleProperty(), each.visible());
            }
        }
        for (ToolWindow toolWindow : workbench.getToolWindows()) {
            WindowState.ToolWindowState each = saved.toolWindow(toolWindow.getId());
            if (each != null) {
                restore(toolWindow.widthProperty(), each.width());
                restore(toolWindow.heightProperty(), each.height());
                restore(toolWindow.weightProperty(), each.weight());
            }
        }
        List<ToolWindow> order = new ArrayList<>(workbench.getToolWindows());
        order.sort(comparing(toolWindow -> {
            WindowState.ToolWindowState each = saved.toolWindow(toolWindow.getId());
            return each == null || each.order() == null ? Integer.MAX_VALUE : each.order();
        }));
        if (!order.equals(workbench.getToolWindows())) {
            workbench.getToolWindows().setAll(order);
        }
    }

    /**
     * Gives back the shortcuts the user changed to the actions the window knows.
     */
    private void restoreShortcuts(WindowState saved) {
        if (workbench == null) {
            return;
        }
        for (Action action : workbench.getActionRegistry().getKnownActions()) {
            KeyCombination shortcut = saved.shortcuts().get(action.getId());
            if (shortcut != null && !action.acceleratorProperty().isBound()) {
                action.setAccelerator(shortcut == KeyCombination.NO_MATCH ? null : shortcut);
            }
        }
    }

    /**
     * Gives a part of the window the value saved, unless none was or the application binds it.
     */
    private static <T> void restore(Property<T> property, @Nullable T value) {
        if (value != null && !property.isBound()) {
            property.setValue(value);
        }
    }

    /**
     * Places the window where it was saved, within the screen showing the most of it, unless no screen shows that
     * place any more.
     */
    private void restoreBounds(WindowState saved) {
        Rectangle2D bounds = saved.bounds();
        if (stage == null || bounds == null) {
            return;
        }
        List<Rectangle2D> areas = Screen.getScreensForRectangle(bounds).stream()
                .map(Screen::getVisualBounds)
                .toList();
        if (areas.isEmpty()) {
            return;
        }
        Rectangle2D fitted = fit(bounds, areas);
        stage.setX(fitted.getMinX());
        stage.setY(fitted.getMinY());
        stage.setWidth(fitted.getWidth());
        stage.setHeight(fitted.getHeight());
        normalBounds = fitted;
        stage.setMaximized(saved.maximized());
    }

    /**
     * Moves bounds within the area showing the most of them, shrinking them to it when larger, such as the bounds of
     * a window saved on a larger screen.
     *
     * @param bounds the bounds
     * @param areas  the areas, such as the visual bounds of the screens, at least one
     * @return the bounds within the area
     */
    static Rectangle2D fit(Rectangle2D bounds, List<Rectangle2D> areas) {
        Rectangle2D area = areas.stream().max(comparingDouble(each -> overlap(bounds, each))).orElseThrow();
        double width = Math.min(bounds.getWidth(), area.getWidth());
        double height = Math.min(bounds.getHeight(), area.getHeight());
        return new Rectangle2D(
                Math.clamp(bounds.getMinX(), area.getMinX(), area.getMaxX() - width),
                Math.clamp(bounds.getMinY(), area.getMinY(), area.getMaxY() - height),
                width, height);
    }

    private static double overlap(Rectangle2D first, Rectangle2D second) {
        double width = Math.min(first.getMaxX(), second.getMaxX()) - Math.max(first.getMinX(), second.getMinX());
        double height = Math.min(first.getMaxY(), second.getMaxY()) - Math.max(first.getMinY(), second.getMinY());
        return width > 0 && height > 0 ? width * height : 0;
    }

    /**
     * Remembers the bounds of the window while neither maximized, iconified nor in full screen, the ones it gets back
     * once restored.
     */
    private void rememberBounds() {
        Stage window = stage;
        if (window == null) {
            return;
        }
        // Read at each change, so that their properties go on telling of the next ones
        Rectangle2D bounds = bounds(window);
        if (bounds != null && !window.isMaximized() && !window.isIconified() && !window.isFullScreen()) {
            normalBounds = bounds;
        }
    }

    /**
     * Gives the bounds of a window, or {@code null} while it has none yet, such as before it first shows.
     */
    private static @Nullable Rectangle2D bounds(Stage stage) {
        double x = stage.getX();
        double y = stage.getY();
        double width = stage.getWidth();
        double height = stage.getHeight();
        return Double.isFinite(x) && Double.isFinite(y) && Double.isFinite(width) && width > 0
                && Double.isFinite(height) && height > 0
                ? new Rectangle2D(x, y, width, height)
                : null;
    }
}
