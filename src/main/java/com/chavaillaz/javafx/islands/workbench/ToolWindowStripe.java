package com.chavaillaz.javafx.islands.workbench;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.jspecify.annotations.Nullable;

/**
 * The column of tool window buttons along a side of the workbench, each showing and hiding its tool window: on the
 * left, those of the tool windows docked on the left at its top and those docked at the bottom at its bottom; on the
 * right, those docked on the right. It takes no room while it holds no button, unless a button is being dragged, so
 * that it can be dropped there.
 * <p>
 * It carries the style classes {@code stripe} and {@code stripe-left} or {@code stripe-right}, its two groups of
 * buttons {@code stripe-group}, its buttons {@code stripe-button}, selected while their tool window shows, and the line
 * marking where a button dragged goes {@code stripe-drop-marker}.
 */
final class ToolWindowStripe extends VBox {

    /** The size of the icons of the buttons, in pixels. */
    static final double ICON_SIZE = 20;

    /** The thickness of the line marking where a button dragged goes, in pixels. */
    static final double MARKER_THICKNESS = 2;

    private final Side side;
    private final VBox top = new VBox();
    private final VBox bottom = new VBox();
    private final Region marker = new Region();
    private final BooleanProperty dragging = new SimpleBooleanProperty(this, "dragging");
    private @Nullable Target marked;

    /**
     * Creates the stripe of a side.
     *
     * @param side {@link Side#LEFT} or {@link Side#RIGHT}
     */
    ToolWindowStripe(Side side) {
        this.side = side;
        getStyleClass().addAll("stripe", "stripe-" + side.name().toLowerCase(Locale.ROOT));
        top.getStyleClass().add("stripe-group");
        bottom.getStyleClass().add("stripe-group");
        marker.getStyleClass().add("stripe-drop-marker");
        marker.setManaged(false);
        marker.setVisible(false);
        marker.setMouseTransparent(true);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        getChildren().addAll(top, spacer, bottom, marker);
        BooleanBinding shown = Bindings.isNotEmpty(top.getChildren())
                .or(Bindings.isNotEmpty(bottom.getChildren()))
                .or(dragging);
        visibleProperty().bind(shown);
        managedProperty().bind(shown);
    }

    /**
     * Shows the buttons of tool windows, in their order: those of the group of the top, then those of the bottom.
     *
     * @param topButtons    the buttons of the group of the top
     * @param bottomButtons the buttons of the group of the bottom, empty on the right
     */
    void show(List<? extends Node> topButtons, List<? extends Node> bottomButtons) {
        top.getChildren().setAll(topButtons);
        bottom.getChildren().setAll(bottomButtons);
    }

    /**
     * Gives the buttons of the stripe, from the top to the bottom.
     *
     * @return the buttons
     */
    List<Node> getButtons() {
        return Stream.concat(top.getChildren().stream(), bottom.getChildren().stream()).toList();
    }

    /**
     * Shows the stripe while a button is dragged, even when it holds none, so that the button can be dropped there.
     *
     * @param dragging {@code true} while a button is dragged
     */
    void setDragging(boolean dragging) {
        this.dragging.set(dragging);
        if (!dragging) {
            mark(null);
        }
    }

    /**
     * Gives where a button dropped at a point goes in this stripe: in the group nearest to the point, before the
     * buttons standing under it.
     *
     * @param sceneX  the horizontal position of the point in the scene
     * @param sceneY  the vertical position of the point in the scene
     * @param dragged the button dragged, left out of the buttons counted
     * @return where the button goes, or {@code null} for a point beside the stripe
     */
    @Nullable Target target(double sceneX, double sceneY, Node dragged) {
        if (!isVisible()) {
            return null;
        }
        Bounds bounds = localToScene(getLayoutBounds());
        if (sceneX < bounds.getMinX() || sceneX > bounds.getMaxX()
                || sceneY < bounds.getMinY() || sceneY > bounds.getMaxY()) {
            return null;
        }
        Point2D point = sceneToLocal(sceneX, sceneY);
        double middle = (top.getBoundsInParent().getMaxY() + bottom.getBoundsInParent().getMinY()) / 2;
        boolean atBottom = side == Side.LEFT && point.getY() > middle;
        VBox group = atBottom ? bottom : top;
        List<Node> buttons = group.getChildren().stream().filter(button -> button != dragged).toList();
        int index = 0;
        double y = atBottom ? bottom.getBoundsInParent().getMaxY() : top.getBoundsInParent().getMinY();
        for (Node button : buttons) {
            Bounds shown = group.localToParent(button.getBoundsInParent());
            if (shown.getCenterY() < point.getY()) {
                index++;
                y = shown.getMaxY();
            } else {
                y = index == 0 ? shown.getMinY() : y;
                break;
            }
        }
        ToolWindowAnchor anchor = side == Side.RIGHT
                ? ToolWindowAnchor.RIGHT
                : atBottom ? ToolWindowAnchor.BOTTOM : ToolWindowAnchor.LEFT;
        return new Target(this, anchor, index, y);
    }

    /**
     * Marks where a button dragged goes with a line, or hides the line.
     *
     * @param target where the button goes in this stripe, or {@code null} to hide the line
     */
    void mark(@Nullable Target target) {
        marked = target != null && target.stripe() == this ? target : null;
        marker.setVisible(marked != null);
        requestLayout();
    }

    @Override
    protected void layoutChildren() {
        super.layoutChildren();
        if (marked != null) {
            double left = snappedLeftInset();
            marker.resizeRelocate(left, snapPositionY(marked.y() - MARKER_THICKNESS / 2),
                    Math.max(0, getWidth() - left - snappedRightInset()), MARKER_THICKNESS);
        }
    }

    /**
     * Where a button dropped goes.
     *
     * @param stripe the stripe the button is dropped on
     * @param anchor the side its tool window then docks on
     * @param index  its place among the tool windows docked on that side, the one dragged left out
     * @param y      the vertical position of the line marking it, in the stripe
     */
    record Target(ToolWindowStripe stripe, ToolWindowAnchor anchor, int index, double y) {
    }
}
