package com.chavaillaz.javafx.islands.workbench;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.beans.property.DoubleProperty;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

/**
 * Lays out the islands of the workbench: the tool windows showing on the left, the content, then those showing on the
 * right, side by side, and those showing at the bottom under the content, between those of the sides, separated by
 * gaps. The tool windows showing on a side share it: stacked from top to bottom on the left and the right, side by
 * side at the bottom, each taking its share.
 * <p>
 * A side takes the width of its first tool window, or its height at the bottom, while the room allows, the content
 * taking what is left and never less than {@link #MIN_CONTENT_WIDTH} by {@link #MIN_CONTENT_HEIGHT} while the tool
 * windows can shrink. Dragging the gap between a side and the content resizes the tool windows showing on that side,
 * and dragging the gap between two tool windows of a side moves the share of one to the other.
 */
final class IslandsPane extends Region {

    /** The gap between two islands, in pixels. */
    static final double GAP = 6;

    /** The narrowest the content gets while the tool windows can narrow, in pixels. */
    static final double MIN_CONTENT_WIDTH = 240;

    /** The lowest the content gets while the tool windows at the bottom can shrink, in pixels. */
    static final double MIN_CONTENT_HEIGHT = 120;

    private final Node content;
    private final List<ToolWindow> order;
    private final Map<ToolWindow, Docked> docked = new HashMap<>();
    private final Map<ToolWindowAnchor, Divider> edges = new HashMap<>();

    /**
     * Creates the pane of a content, the tool windows docked afterwards.
     *
     * @param content the island of the content
     * @param order   the tool windows of the workbench, whose order is the one of their islands on a side
     */
    IslandsPane(Node content, List<ToolWindow> order) {
        this.content = content;
        this.order = order;
        getStyleClass().add("islands");
        getChildren().add(content);
        for (ToolWindowAnchor anchor : ToolWindowAnchor.values()) {
            Divider edge = new Divider(anchor, null);
            edges.put(anchor, edge);
            getChildren().add(edge);
        }
    }

    /**
     * Docks a tool window, its island shown while the tool window is visible.
     *
     * @param toolWindow the tool window
     * @param island     the island showing it
     */
    void dock(ToolWindow toolWindow, Node island) {
        if (docked.containsKey(toolWindow)) {
            return;
        }
        Divider split = new Divider(null, toolWindow);
        Subscription layingOut = toolWindow.visibleProperty().subscribe(this::requestLayout)
                .and(toolWindow.anchorProperty().subscribe(this::requestLayout))
                .and(toolWindow.widthProperty().subscribe(this::requestLayout))
                .and(toolWindow.heightProperty().subscribe(this::requestLayout))
                .and(toolWindow.weightProperty().subscribe(this::requestLayout));
        island.visibleProperty().bind(toolWindow.visibleProperty());
        island.managedProperty().bind(toolWindow.visibleProperty());
        docked.put(toolWindow, new Docked(island, split, layingOut));
        getChildren().addAll(1, List.of(island, split));
    }

    /**
     * Undocks a tool window, its island and the gap after it leaving the pane.
     *
     * @param toolWindow the tool window, docked or not
     */
    void undock(ToolWindow toolWindow) {
        Docked each = docked.remove(toolWindow);
        if (each != null) {
            each.layingOut().unsubscribe();
            each.island().visibleProperty().unbind();
            each.island().managedProperty().unbind();
            getChildren().removeAll(each.island(), each.split());
            docked.values().forEach(other -> other.split().forget(toolWindow));
        }
    }

    @Override
    protected void layoutChildren() {
        double top = snappedTopInset();
        double height = getHeight() - top - snappedBottomInset();
        double left = snappedLeftInset();
        double right = getWidth() - snappedRightInset();
        double room = right - left - MIN_CONTENT_WIDTH;
        docked.values().forEach(each -> each.split().setVisible(false));
        edges.values().forEach(edge -> edge.setVisible(false));

        List<ToolWindow> leftSide = shown(ToolWindowAnchor.LEFT);
        if (!leftSide.isEmpty()) {
            double width = snapSizeX(allot(thickness(leftSide), ToolWindow.MIN_WIDTH, room - GAP));
            stack(leftSide, left, top, width, height);
            place(edges.get(ToolWindowAnchor.LEFT), left + width, top, GAP, height);
            left += width + GAP;
            room -= width + GAP;
        }
        List<ToolWindow> rightSide = shown(ToolWindowAnchor.RIGHT);
        if (!rightSide.isEmpty()) {
            double width = snapSizeX(allot(thickness(rightSide), ToolWindow.MIN_WIDTH, room - GAP));
            stack(rightSide, right - width, top, width, height);
            place(edges.get(ToolWindowAnchor.RIGHT), right - width - GAP, top, GAP, height);
            right -= width + GAP;
        }
        double width = Math.max(0, right - left);
        double contentHeight = height;
        List<ToolWindow> bottomSide = shown(ToolWindowAnchor.BOTTOM);
        if (!bottomSide.isEmpty()) {
            double bottomHeight = snapSizeY(allot(thickness(bottomSide), ToolWindow.MIN_HEIGHT,
                    height - MIN_CONTENT_HEIGHT - GAP));
            contentHeight -= bottomHeight + GAP;
            stack(bottomSide, left, top + contentHeight + GAP, width, bottomHeight);
            place(edges.get(ToolWindowAnchor.BOTTOM), left, top + contentHeight, width, GAP);
        }
        content.resizeRelocate(left, top, width, Math.max(0, contentHeight));
    }

    @Override
    protected double computeMinWidth(double height) {
        return snappedLeftInset() + MIN_CONTENT_WIDTH + snappedRightInset();
    }

    @Override
    protected double computePrefWidth(double height) {
        double width = snappedLeftInset() + MIN_CONTENT_WIDTH + snappedRightInset();
        for (ToolWindowAnchor anchor : List.of(ToolWindowAnchor.LEFT, ToolWindowAnchor.RIGHT)) {
            List<ToolWindow> side = shown(anchor);
            if (!side.isEmpty()) {
                width += Math.max(thickness(side), ToolWindow.MIN_WIDTH) + GAP;
            }
        }
        return width;
    }

    @Override
    protected double computeMinHeight(double width) {
        return snappedTopInset() + snappedBottomInset();
    }

    @Override
    protected double computePrefHeight(double width) {
        List<ToolWindow> bottomSide = shown(ToolWindowAnchor.BOTTOM);
        double height = content.prefHeight(-1)
                + (bottomSide.isEmpty() ? 0 : Math.max(thickness(bottomSide), ToolWindow.MIN_HEIGHT) + GAP);
        for (ToolWindowAnchor anchor : List.of(ToolWindowAnchor.LEFT, ToolWindowAnchor.RIGHT)) {
            List<ToolWindow> side = shown(anchor);
            double stacked = GAP * Math.max(0, side.size() - 1);
            for (ToolWindow toolWindow : side) {
                stacked += docked.get(toolWindow).island().prefHeight(-1);
            }
            height = Math.max(height, stacked);
        }
        return snappedTopInset() + height + snappedBottomInset();
    }

    /**
     * Gives the tool windows showing on a side, in their order.
     */
    List<ToolWindow> shown(ToolWindowAnchor anchor) {
        return order.stream()
                .filter(each -> docked.containsKey(each) && each.isVisible() && each.getAnchor() == anchor)
                .toList();
    }

    /**
     * Gives the gap after a tool window, between it and the next one showing on its side, for the tests to drag it.
     */
    @Nullable Region getSplit(ToolWindow toolWindow) {
        Docked each = docked.get(toolWindow);
        return each == null ? null : each.split();
    }

    /**
     * Gives the gap between a side and the content, for the tests to drag it.
     */
    Region getEdge(ToolWindowAnchor anchor) {
        return edges.get(anchor);
    }

    /**
     * Stacks the islands of the tool windows showing on a side, each taking its share of the length of the side: from
     * top to bottom on the left and the right, from left to right at the bottom.
     */
    private void stack(List<ToolWindow> side, double x, double y, double width, double height) {
        boolean vertical = side.getFirst().getAnchor() != ToolWindowAnchor.BOTTOM;
        double length = Math.max(0, (vertical ? height : width) - GAP * (side.size() - 1));
        double total = side.stream().mapToDouble(IslandsPane::weight).sum();
        double at = vertical ? y : x;
        double left = length;
        for (int index = 0; index < side.size(); index++) {
            ToolWindow toolWindow = side.get(index);
            boolean last = index == side.size() - 1;
            double share = last ? left : snap(vertical, length * weight(toolWindow) / total);
            Docked each = docked.get(toolWindow);
            if (vertical) {
                each.island().resizeRelocate(x, at, width, share);
            } else {
                each.island().resizeRelocate(at, y, share, height);
            }
            if (!last) {
                each.split().setCursor(vertical ? Cursor.V_RESIZE : Cursor.H_RESIZE);
                if (vertical) {
                    place(each.split(), x, at + share, width, GAP);
                } else {
                    place(each.split(), at + share, y, GAP, height);
                }
            }
            at += share + GAP;
            left -= share;
        }
    }

    private double snap(boolean vertical, double size) {
        return vertical ? snapSizeY(size) : snapSizeX(size);
    }

    private static void place(Region divider, double x, double y, double width, double height) {
        divider.resizeRelocate(x, y, width, height);
        divider.setVisible(true);
    }

    /**
     * Gives the size a side takes while the room allows: the one of its first tool window, its minimum at least.
     */
    private static double allot(double wanted, double min, double room) {
        return Math.max(0, Math.min(Math.max(wanted, min), room));
    }

    /**
     * Gives the size of a side, the one of its first tool window showing: its width, or its height at the bottom.
     */
    private static double thickness(List<ToolWindow> side) {
        ToolWindow first = side.getFirst();
        return first.getAnchor() == ToolWindowAnchor.BOTTOM
                ? valid(first.getHeight(), ToolWindow.DEFAULT_HEIGHT)
                : valid(first.getWidth(), ToolWindow.DEFAULT_WIDTH);
    }

    private static double weight(ToolWindow toolWindow) {
        return valid(toolWindow.getWeight(), ToolWindow.DEFAULT_WEIGHT);
    }

    /**
     * Gives a size, or the one by default for a size an application set wrong, such as a negative one.
     */
    private static double valid(double size, double fallback) {
        return Double.isFinite(size) && size > 0 ? size : fallback;
    }

    /**
     * Gives the widest a side can get, beside the other side and the content.
     */
    private double widestSide(ToolWindowAnchor anchor) {
        double room = getWidth() - snappedLeftInset() - snappedRightInset() - MIN_CONTENT_WIDTH - GAP;
        ToolWindowAnchor opposite = anchor == ToolWindowAnchor.LEFT ? ToolWindowAnchor.RIGHT : ToolWindowAnchor.LEFT;
        List<ToolWindow> other = shown(opposite);
        if (!other.isEmpty()) {
            room -= docked.get(other.getFirst()).island().getLayoutBounds().getWidth() + GAP;
        }
        return Math.max(ToolWindow.MIN_WIDTH, room);
    }

    /**
     * Gives the highest the bottom can get, under the content.
     */
    private double highestBottom() {
        double room = getHeight() - snappedTopInset() - snappedBottomInset() - MIN_CONTENT_HEIGHT - GAP;
        return Math.max(ToolWindow.MIN_HEIGHT, room);
    }

    private record Docked(Node island, Divider split, Subscription layingOut) {
    }

    /**
     * A gap dragged to resize: the one between a side and the content, resizing the tool windows showing on that
     * side, or the one after a tool window, moving the share of the tool window to the next one showing on its side.
     */
    private final class Divider extends Region {

        private final @Nullable ToolWindowAnchor edge;
        private final @Nullable ToolWindow before;
        private double pressedAt;
        private double pressedSize;
        private double pressedNext;
        private @Nullable ToolWindow next;

        private Divider(@Nullable ToolWindowAnchor edge, @Nullable ToolWindow before) {
            this.edge = edge;
            this.before = before;
            getStyleClass().add("island-divider");
            setManaged(false);
            setVisible(false);
            if (edge != null) {
                setCursor(edge == ToolWindowAnchor.BOTTOM ? Cursor.V_RESIZE : Cursor.H_RESIZE);
            }
            setOnMousePressed(this::press);
            setOnMouseDragged(this::drag);
        }

        private void press(MouseEvent event) {
            if (edge != null) {
                List<ToolWindow> side = shown(edge);
                pressedAt = edge == ToolWindowAnchor.BOTTOM ? event.getScreenY() : event.getScreenX();
                pressedSize = side.isEmpty() ? 0 : length(docked.get(side.getFirst()).island(), edge);
            } else if (before != null) {
                List<ToolWindow> side = shown(before.getAnchor());
                int index = side.indexOf(before);
                next = index >= 0 && index < side.size() - 1 ? side.get(index + 1) : null;
                boolean vertical = before.getAnchor() != ToolWindowAnchor.BOTTOM;
                pressedAt = vertical ? event.getScreenY() : event.getScreenX();
                pressedSize = next == null ? 0 : stackLength(docked.get(before).island(), vertical);
                pressedNext = next == null ? 0 : stackLength(docked.get(next).island(), vertical);
            }
            event.consume();
        }

        /**
         * Forgets a tool window undocked, which a gap dragged last holds as the one after it.
         */
        private void forget(ToolWindow toolWindow) {
            if (next == toolWindow) {
                next = null;
            }
        }

        private void drag(MouseEvent event) {
            if (edge != null) {
                resizeSide(edge, event);
            } else if (before != null && next != null) {
                share(before, next, event);
            }
            event.consume();
        }

        /**
         * Resizes the tool windows showing on a side, along the drag of the gap between the side and the content.
         */
        private void resizeSide(ToolWindowAnchor anchor, MouseEvent event) {
            double moved = (anchor == ToolWindowAnchor.BOTTOM ? event.getScreenY() : event.getScreenX()) - pressedAt;
            double size = switch (anchor) {
                case LEFT -> Math.clamp(pressedSize + moved, ToolWindow.MIN_WIDTH, widestSide(anchor));
                case RIGHT -> Math.clamp(pressedSize - moved, ToolWindow.MIN_WIDTH, widestSide(anchor));
                case BOTTOM -> Math.clamp(pressedSize - moved, ToolWindow.MIN_HEIGHT, highestBottom());
            };
            for (ToolWindow each : shown(anchor)) {
                DoubleProperty side = anchor == ToolWindowAnchor.BOTTOM ? each.heightProperty() : each.widthProperty();
                // A size the application binds is left to its binding
                if (!side.isBound()) {
                    side.set(size);
                }
            }
        }

        /**
         * Moves the share of a tool window to the next one along the drag of the gap between them, each keeping its
         * minimum while the two have the room, unless the application binds the share of one of them.
         */
        private void share(ToolWindow first, ToolWindow second, MouseEvent event) {
            boolean vertical = first.getAnchor() != ToolWindowAnchor.BOTTOM;
            double moved = (vertical ? event.getScreenY() : event.getScreenX()) - pressedAt;
            double both = pressedSize + pressedNext;
            double min = vertical ? ToolWindow.MIN_HEIGHT : ToolWindow.MIN_WIDTH;
            if (both <= 2 * min || first.weightProperty().isBound() || second.weightProperty().isBound()) {
                return;
            }
            double length = Math.clamp(pressedSize + moved, min, both - min);
            double weights = weight(first) + weight(second);
            first.setWeight(weights * length / both);
            second.setWeight(weights - first.getWeight());
        }

        private static double length(Node island, ToolWindowAnchor anchor) {
            return anchor == ToolWindowAnchor.BOTTOM
                    ? island.getLayoutBounds().getHeight()
                    : island.getLayoutBounds().getWidth();
        }

        private static double stackLength(Node island, boolean vertical) {
            return vertical ? island.getLayoutBounds().getHeight() : island.getLayoutBounds().getWidth();
        }
    }
}
