package com.chavaillaz.javafx.islands.workbench;

import static java.util.Comparator.comparing;
import static java.util.Comparator.naturalOrder;
import static java.util.Comparator.nullsLast;
import static java.util.Objects.requireNonNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.KeyCombination;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.theme.ThemeMode;

/**
 * How the user left the main window, which the next run restores: the bounds of the window, whether it was maximized,
 * the theme chosen, each tool window, the shortcuts the user changed, and the tabs open.
 * <p>
 * It is plain data, which {@link WorkbenchState} captures and applies, and a {@link StateStore} keeps as text values
 * ({@link #toValues()}), so that a store can keep it anywhere. A part missing, or that could not be read, is
 * {@code null}, and leaves its part of the window as the application made it. The values carry the version of their
 * format ({@link #FORMAT}): values of a later format, written by a later release of the library, are left out rather
 * than misread.
 *
 * @param bounds      the bounds of the window neither maximized, iconified nor in full screen, or {@code null}
 * @param maximized   whether the window was maximized
 * @param theme       the theme the user chose, or {@code null}
 * @param toolWindows the tool windows, in their order
 * @param shortcuts   the shortcuts the user gave actions, by the identifier of the action,
 *                    {@link KeyCombination#NO_MATCH} for an action the user left without shortcut
 * @param tabs        the tabs open, in their order
 */
public record WindowState(@Nullable Rectangle2D bounds, boolean maximized, @Nullable ThemeMode theme,
                          List<ToolWindowState> toolWindows, Map<String, KeyCombination> shortcuts,
                          List<TabState> tabs) {

    /** The state of a window never saved, restoring nothing. */
    public static final WindowState EMPTY = new WindowState(null, false, null, List.of(), Map.of(), List.of());

    /** The version of the format of the values, which a release changing what it saves raises. */
    public static final int FORMAT = 1;

    private static final String VERSION = "version";
    private static final String WINDOW = "window.";
    private static final String THEME = "theme";
    private static final String TOOL_WINDOW = "toolWindow.";
    private static final String SHORTCUT = "shortcut.";
    private static final String TAB = "tab.";
    private static final Pattern TOOL_WINDOW_KEY =
            Pattern.compile("toolWindow\\.(.+)\\.(order|anchor|visible|width|height|weight)");
    private static final Pattern TAB_KEY = Pattern.compile("tab\\.(\\d+)\\.(id|pinned|selected)");

    /**
     * Creates the state of a window, copying its parts.
     *
     * @param bounds      the bounds of the window neither maximized, iconified nor in full screen, or {@code null}
     * @param maximized   whether the window was maximized
     * @param theme       the theme the user chose, or {@code null}
     * @param toolWindows the tool windows, in their order
     * @param shortcuts   the shortcuts the user gave actions, by the identifier of the action
     * @param tabs        the tabs open, in their order
     */
    public WindowState {
        toolWindows = List.copyOf(toolWindows);
        shortcuts = Map.copyOf(shortcuts);
        tabs = List.copyOf(tabs);
    }

    /**
     * Gives the state of a tool window.
     *
     * @param id the identifier of the tool window
     * @return the state, or {@code null} for a tool window of which nothing was saved
     */
    public @Nullable ToolWindowState toolWindow(String id) {
        return toolWindows.stream().filter(each -> each.id().equals(id)).findFirst().orElse(null);
    }

    /**
     * Gives the state as text values, as a store keeps it, such as {@code window.width} or
     * {@code toolWindow.records.visible}.
     *
     * @return the values, by their key
     */
    public Map<String, String> toValues() {
        Map<String, String> values = new TreeMap<>();
        values.put(VERSION, Integer.toString(FORMAT));
        if (bounds != null) {
            values.put(WINDOW + "x", Double.toString(bounds.getMinX()));
            values.put(WINDOW + "y", Double.toString(bounds.getMinY()));
            values.put(WINDOW + "width", Double.toString(bounds.getWidth()));
            values.put(WINDOW + "height", Double.toString(bounds.getHeight()));
        }
        values.put(WINDOW + "maximized", Boolean.toString(maximized));
        if (theme != null) {
            values.put(THEME, theme.name());
        }
        for (ToolWindowState toolWindow : toolWindows) {
            String key = TOOL_WINDOW + toolWindow.id() + '.';
            putIfPresent(values, key + "order", toolWindow.order());
            putIfPresent(values, key + "anchor", toolWindow.anchor() == null ? null : toolWindow.anchor().name());
            putIfPresent(values, key + "visible", toolWindow.visible());
            putIfPresent(values, key + "width", toolWindow.width());
            putIfPresent(values, key + "height", toolWindow.height());
            putIfPresent(values, key + "weight", toolWindow.weight());
        }
        shortcuts.forEach((id, shortcut) -> values.put(SHORTCUT + id, shortcut == KeyCombination.NO_MATCH
                ? ""
                : shortcut.getName()));
        for (int index = 0; index < tabs.size(); index++) {
            TabState tab = tabs.get(index);
            values.put(TAB + index + ".id", tab.id());
            values.put(TAB + index + ".pinned", Boolean.toString(tab.pinned()));
            values.put(TAB + index + ".selected", Boolean.toString(tab.selected()));
        }
        return values;
    }

    /**
     * Reads the state from text values, as a store keeps them, leaving out a value that cannot be read.
     *
     * @param values the values, by their key
     * @return the state, the one of a window never saved for values of a later format, or of a version damaged
     */
    public static WindowState fromValues(Map<String, String> values) {
        if (!readable(values.get(VERSION))) {
            return EMPTY;
        }
        Double x = number(values.get(WINDOW + "x"));
        Double y = number(values.get(WINDOW + "y"));
        Double width = size(values.get(WINDOW + "width"));
        Double height = size(values.get(WINDOW + "height"));
        Rectangle2D bounds = x == null || y == null || width == null || height == null
                ? null
                : new Rectangle2D(x, y, width, height);
        return new WindowState(bounds, Boolean.TRUE.equals(bool(values.get(WINDOW + "maximized"))),
                constant(ThemeMode::valueOf, values.get(THEME)), toolWindows(values), shortcuts(values), tabs(values));
    }

    /**
     * Tells whether values of a version can be read: those of this format, or saved before the values carried their
     * version, rather than those of a later format or of a version damaged.
     */
    private static boolean readable(@Nullable String version) {
        if (version == null) {
            return true;
        }
        try {
            int format = Integer.parseInt(version.strip());
            return format >= 1 && format <= FORMAT;
        } catch (NumberFormatException damaged) {
            return false;
        }
    }

    private static List<ToolWindowState> toolWindows(Map<String, String> values) {
        Map<String, Map<String, String>> parts = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            Matcher matcher = TOOL_WINDOW_KEY.matcher(key);
            if (matcher.matches()) {
                parts.computeIfAbsent(matcher.group(1), id -> new LinkedHashMap<>()).put(matcher.group(2), value);
            }
        });
        List<ToolWindowState> toolWindows = new ArrayList<>();
        parts.forEach((id, part) -> {
            Double order = number(part.get("order"));
            toolWindows.add(new ToolWindowState(id,
                    order == null || order < 0 ? null : order.intValue(),
                    constant(ToolWindowAnchor::valueOf, part.get("anchor")),
                    bool(part.get("visible")),
                    size(part.get("width")),
                    size(part.get("height")),
                    size(part.get("weight"))));
        });
        toolWindows.sort(comparing(ToolWindowState::order, nullsLast(naturalOrder())));
        return toolWindows;
    }

    private static Map<String, KeyCombination> shortcuts(Map<String, String> values) {
        Map<String, KeyCombination> shortcuts = new LinkedHashMap<>();
        values.forEach((key, value) -> {
            if (key.startsWith(SHORTCUT) && key.length() > SHORTCUT.length()) {
                KeyCombination shortcut = value.isBlank()
                        ? KeyCombination.NO_MATCH
                        : constant(KeyCombination::valueOf, value);
                if (shortcut != null) {
                    shortcuts.put(key.substring(SHORTCUT.length()), shortcut);
                }
            }
        });
        return shortcuts;
    }

    private static List<TabState> tabs(Map<String, String> values) {
        Map<Integer, Map<String, String>> parts = new TreeMap<>();
        values.forEach((key, value) -> {
            Matcher matcher = TAB_KEY.matcher(key);
            if (matcher.matches()) {
                try {
                    parts.computeIfAbsent(Integer.parseInt(matcher.group(1)), index -> new LinkedHashMap<>())
                            .put(matcher.group(2), value);
                } catch (NumberFormatException tooLong) {
                    // Not a tab of this state, which numbers them from zero
                }
            }
        });
        return parts.values().stream()
                .filter(part -> part.get("id") != null && !part.get("id").isEmpty())
                .map(part -> new TabState(part.get("id"), Boolean.TRUE.equals(bool(part.get("pinned"))),
                        Boolean.TRUE.equals(bool(part.get("selected")))))
                .toList();
    }

    private static void putIfPresent(Map<String, String> values, String key, @Nullable Object value) {
        if (value != null) {
            values.put(key, value.toString());
        }
    }

    private static @Nullable Double number(@Nullable String value) {
        if (value == null) {
            return null;
        }
        try {
            double number = Double.parseDouble(value);
            return Double.isFinite(number) ? number : null;
        } catch (NumberFormatException damaged) {
            return null;
        }
    }

    /**
     * Reads a size, rather than a value missing or damaged, such as a negative one.
     */
    private static @Nullable Double size(@Nullable String value) {
        Double number = number(value);
        return number == null || number <= 0 ? null : number;
    }

    private static @Nullable Boolean bool(@Nullable String value) {
        return "true".equals(value) ? Boolean.TRUE : "false".equals(value) ? Boolean.FALSE : null;
    }

    private static <T> @Nullable T constant(Function<String, T> parser, @Nullable String value) {
        if (value == null) {
            return null;
        }
        try {
            return parser.apply(value);
        } catch (IllegalArgumentException damaged) {
            return null;
        }
    }

    /**
     * How the user left a tool window, a part missing being {@code null}.
     *
     * @param id      the identifier of the tool window
     * @param order   its place among the tool windows of the workbench, from zero
     * @param anchor  the side it docked on
     * @param visible whether it showed
     * @param width   its width, in pixels
     * @param height  its height when docked at the bottom, in pixels
     * @param weight  its share of its side, beside the other tool windows showing there
     */
    public record ToolWindowState(String id, @Nullable Integer order, @Nullable ToolWindowAnchor anchor,
                                  @Nullable Boolean visible, @Nullable Double width, @Nullable Double height,
                                  @Nullable Double weight) {

        /**
         * Creates the state of a tool window.
         *
         * @param id      the identifier of the tool window
         * @param order   its place among the tool windows of the workbench, from zero
         * @param anchor  the side it docked on
         * @param visible whether it showed
         * @param width   its width, in pixels
         * @param height  its height when docked at the bottom, in pixels
         * @param weight  its share of its side, beside the other tool windows showing there
         */
        public ToolWindowState {
            requireNonNull(id, "id");
        }
    }

    /**
     * A tab the user left open.
     *
     * @param id       the identifier of the tab, through which the application opens it again
     * @param pinned   whether it was pinned
     * @param selected whether it was the one selected
     */
    public record TabState(String id, boolean pinned, boolean selected) {

        /**
         * Creates the state of a tab.
         *
         * @param id       the identifier of the tab, through which the application opens it again
         * @param pinned   whether it was pinned
         * @param selected whether it was the one selected
         */
        public TabState {
            requireNonNull(id, "id");
        }
    }
}
