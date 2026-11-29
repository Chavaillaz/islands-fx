package com.chavaillaz.javafx.islands.control;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import java.util.List;
import javafx.beans.DefaultProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.PopupControl;
import javafx.scene.control.Skin;
import javafx.stage.Screen;

import org.jspecify.annotations.Nullable;

/**
 * A panel floating next to a node, such as the details of a value or a few settings: a title, if any, over its
 * content. It goes away once the user clicks beside it or presses the escape key.
 * <p>
 * It shows on a side of its owner, below unless told otherwise, or on the opposite side when the screen has no room
 * there. As a menu, it takes the stylesheets of the window of its owner. It carries the style class {@code popover},
 * and its title {@code popover-title}. An FXML file declares its content as its child.
 */
@DefaultProperty("content")
public final class Popover extends PopupControl {

    /** The gap between the popover and its owner, in pixels. */
    public static final double GAP = 4;

    private final ObjectProperty<@Nullable Node> content = new SimpleObjectProperty<>(this, "content");
    private final StringProperty title = new SimpleStringProperty(this, "title", "");
    private final ObjectProperty<Side> side = new SimpleObjectProperty<>(this, "side", Side.BOTTOM);

    /**
     * Creates a popover showing nothing yet.
     */
    public Popover() {
        getStyleClass().add("popover");
        setAutoHide(true);
        setHideOnEscape(true);
        setAnchorLocation(AnchorLocation.CONTENT_TOP_LEFT);
    }

    /**
     * Creates a popover showing a content.
     *
     * @param content what the popover shows
     */
    public Popover(Node content) {
        this();
        setContent(content);
    }

    /**
     * Gives what the popover shows, under its title.
     *
     * @return the property of the content, holding {@code null} for none
     */
    public ObjectProperty<@Nullable Node> contentProperty() {
        return content;
    }

    /**
     * Gives what the popover shows.
     *
     * @return the content, or {@code null} for none
     */
    public @Nullable Node getContent() {
        return content.get();
    }

    /**
     * Changes what the popover shows.
     *
     * @param content the content, or {@code null} for none
     */
    public void setContent(@Nullable Node content) {
        this.content.set(content);
    }

    /**
     * Gives the title over the content.
     *
     * @return the property of the title, empty for none
     */
    public StringProperty titleProperty() {
        return title;
    }

    /**
     * Gives the title over the content.
     *
     * @return the title, empty for none
     */
    public String getTitle() {
        return requireNonNullElse(title.get(), "");
    }

    /**
     * Changes the title over the content.
     *
     * @param title the title, empty for none
     */
    public void setTitle(String title) {
        this.title.set(title);
    }

    /**
     * Gives the side of its owner the popover shows on, when the screen has the room.
     *
     * @return the property of the side, {@link Side#BOTTOM} unless told otherwise, or while {@code null}
     */
    public ObjectProperty<Side> sideProperty() {
        return side;
    }

    /**
     * Gives the side of its owner the popover shows on, when the screen has the room.
     *
     * @return the side
     */
    public Side getSide() {
        return requireNonNullElse(side.get(), Side.BOTTOM);
    }

    /**
     * Changes the side of its owner the popover shows on, when the screen has the room.
     *
     * @param side the side, such as {@link Side#TOP} for a node along the bottom of the window
     */
    public void setSide(Side side) {
        this.side.set(side);
    }

    /**
     * Shows the popover next to a node: on its side, aligned with its start, or on the opposite side when the screen
     * has no room there.
     *
     * @param owner the node, in a window showing
     * @throws IllegalStateException when the node stands in no window showing
     */
    public void show(Node owner) {
        Scene scene = requireNonNull(owner, "owner").getScene();
        if (scene == null || scene.getWindow() == null || !scene.getWindow().isShowing()) {
            throw new IllegalStateException("The owner of a popover stands in no window showing");
        }
        // Styled as it will show, a content given while hidden included, so that its size is known before it shows
        getScene().getStylesheets().setAll(scene.getStylesheets());
        getScene().getRoot().applyCss();
        Bounds bounds = owner.localToScreen(owner.getLayoutBounds());
        Point2D position = position(bounds, prefWidth(-1), prefHeight(-1), screen(bounds));
        show(owner, position.getX(), position.getY());
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new PopoverSkin(this);
    }

    /**
     * Gives where the popover shows next to the bounds of its owner on the screen: on its side when the screen has the
     * room, otherwise on the opposite side when that one has it.
     *
     * @param owner  the bounds of the owner on the screen
     * @param width  the width of the popover
     * @param height the height of the popover
     * @param screen the bounds of the screen showing the owner
     * @return the top left corner of the popover on the screen
     */
    Point2D position(Bounds owner, double width, double height, Rectangle2D screen) {
        Side wanted = getSide();
        Point2D position = position(wanted, owner, width, height);
        if (fits(wanted, position, width, height, screen)) {
            return position;
        }
        Point2D opposite = position(opposite(wanted), owner, width, height);
        return fits(opposite(wanted), opposite, width, height, screen) ? opposite : position;
    }

    private static Point2D position(Side side, Bounds owner, double width, double height) {
        return switch (side) {
            case TOP -> new Point2D(owner.getMinX(), owner.getMinY() - GAP - height);
            case BOTTOM -> new Point2D(owner.getMinX(), owner.getMaxY() + GAP);
            case LEFT -> new Point2D(owner.getMinX() - GAP - width, owner.getMinY());
            case RIGHT -> new Point2D(owner.getMaxX() + GAP, owner.getMinY());
        };
    }

    /**
     * Tells whether a popover stands clear of the edge of the screen on the side of its owner it shows on: the popup
     * window keeps it on the screen along the other edges, as it does for a menu.
     */
    private static boolean fits(Side side, Point2D position, double width, double height, Rectangle2D screen) {
        return switch (side) {
            case TOP -> position.getY() >= screen.getMinY();
            case BOTTOM -> position.getY() + height <= screen.getMaxY();
            case LEFT -> position.getX() >= screen.getMinX();
            case RIGHT -> position.getX() + width <= screen.getMaxX();
        };
    }

    private static Side opposite(Side side) {
        return switch (side) {
            case TOP -> Side.BOTTOM;
            case BOTTOM -> Side.TOP;
            case LEFT -> Side.RIGHT;
            case RIGHT -> Side.LEFT;
        };
    }

    private static Rectangle2D screen(Bounds bounds) {
        List<Screen> screens = Screen.getScreensForRectangle(bounds.getMinX(), bounds.getMinY(),
                Math.max(1, bounds.getWidth()), Math.max(1, bounds.getHeight()));
        return (screens.isEmpty() ? Screen.getPrimary() : screens.getFirst()).getVisualBounds();
    }
}
