package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.event.EventType;
import javafx.geometry.Bounds;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("IslandsPane")
class IslandsPaneTest {

    private final Region content = new StackPane();
    private final List<ToolWindow> order = new ArrayList<>();
    private final IslandsPane pane = new IslandsPane(content, order);
    private final Region leftIsland = new StackPane();
    private final Region rightIsland = new StackPane();
    private final ToolWindow left = toolWindow("left", ToolWindowAnchor.LEFT, 300);
    private final ToolWindow right = toolWindow("right", ToolWindowAnchor.RIGHT, 200);

    @Test
    @DisplayName("Gives the tool windows their width, and the content what is left")
    void givesToolWindowsTheirWidth() {
        dock(left, leftIsland);
        dock(right, rightIsland);
        layout(1000);

        assertBounds(leftIsland, 0, 300);
        assertBounds(content, 306, 794);
        assertBounds(rightIsland, 800, 1000);
    }

    @Test
    @DisplayName("Gives the content the room of the tool windows hidden")
    void givesContentRoomOfHiddenToolWindows() {
        dock(left, leftIsland);
        left.setVisible(false);
        layout(1000);

        assertThat(leftIsland.isVisible()).isFalse();
        assertThat(pane.getEdge(ToolWindowAnchor.LEFT).isVisible()).isFalse();
        assertBounds(content, 0, 1000);
    }

    @Test
    @DisplayName("Narrows the tool windows rather than the content when the room lacks")
    void narrowsToolWindowsFirst() {
        left.setWidth(900);
        dock(left, leftIsland);
        layout(1000);

        assertBounds(leftIsland, 0, 1000 - IslandsPane.MIN_CONTENT_WIDTH - IslandsPane.GAP);
        assertBounds(content, 1000 - IslandsPane.MIN_CONTENT_WIDTH, 1000);
    }

    @Test
    @DisplayName("Resizes a side by the gap between it and the content, within the room the content leaves")
    void resizesSideByItsGap() {
        dock(left, leftIsland);
        dock(right, rightIsland);
        layout(1000);

        drag(pane.getEdge(ToolWindowAnchor.LEFT), 303, 353);
        assertThat(left.getWidth()).isEqualTo(350);

        drag(pane.getEdge(ToolWindowAnchor.RIGHT), 797, 747);
        assertThat(right.getWidth()).isEqualTo(250);

        drag(pane.getEdge(ToolWindowAnchor.LEFT), 353, 1000);
        assertThat(left.getWidth()).isEqualTo(1000 - IslandsPane.MIN_CONTENT_WIDTH - 2 * IslandsPane.GAP - 250);

        drag(pane.getEdge(ToolWindowAnchor.LEFT), 353, 0);
        assertThat(left.getWidth()).isEqualTo(ToolWindow.MIN_WIDTH);
    }

    @Test
    @DisplayName("Stacks the tool windows showing on a side, each taking its share of its height")
    void stacksToolWindowsOfSide() {
        ToolWindow structure = toolWindow("structure", ToolWindowAnchor.LEFT, 500);
        Region structureIsland = new StackPane();
        structure.setWeight(3);
        dock(left, leftIsland);
        dock(structure, structureIsland);
        layout(1000);

        double shared = 500 - IslandsPane.GAP;
        assertThat(leftIsland.getBoundsInParent()).satisfies(bounds -> {
            assertThat(bounds.getWidth()).isEqualTo(300);
            assertThat(bounds.getHeight()).isEqualTo(Math.round(shared / 4));
        });
        assertThat(structureIsland.getBoundsInParent()).satisfies(bounds -> {
            assertThat(bounds.getWidth()).isEqualTo(300);
            assertThat(bounds.getMaxY()).isEqualTo(500);
            assertThat(bounds.getMinY()).isEqualTo(leftIsland.getBoundsInParent().getMaxY() + IslandsPane.GAP);
        });
        assertBounds(content, 306, 1000);
        assertThat(pane.getSplit(left).isVisible()).isTrue();
        assertThat(pane.getSplit(structure).isVisible()).isFalse();
    }

    @Test
    @DisplayName("Moves the share of a tool window to the next one by the gap between them, each keeping its minimum")
    void movesShareByGapBetween() {
        ToolWindow structure = toolWindow("structure", ToolWindowAnchor.LEFT, 300);
        dock(left, leftIsland);
        dock(structure, new StackPane());
        layout(1000);
        Node split = pane.getSplit(left);
        double top = leftIsland.getBoundsInParent().getHeight();

        assertThat(split.getCursor()).isEqualTo(Cursor.V_RESIZE);
        dragVertically(split, top, top + 50);
        assertThat(leftIsland.getBoundsInParent().getHeight()).isEqualTo(top + 50);
        assertThat(left.getWeight() + structure.getWeight()).isEqualTo(2 * ToolWindow.DEFAULT_WEIGHT);

        dragVertically(split, top, 0);
        assertThat(leftIsland.getBoundsInParent().getHeight()).isEqualTo(ToolWindow.MIN_HEIGHT);
    }

    @Test
    @DisplayName("Leaves the sizes and the shares the application binds to their binding while the user drags a gap")
    void leavesBoundSizesToTheirBinding() {
        ToolWindow structure = toolWindow("structure", ToolWindowAnchor.LEFT, 300);
        dock(left, leftIsland);
        dock(structure, new StackPane());
        left.widthProperty().bind(new SimpleDoubleProperty(300));
        structure.weightProperty().bind(new SimpleDoubleProperty(ToolWindow.DEFAULT_WEIGHT));
        layout(1000);
        double top = leftIsland.getBoundsInParent().getHeight();

        drag(pane.getEdge(ToolWindowAnchor.LEFT), 303, 353);
        assertThat(left.getWidth()).isEqualTo(300);
        assertThat(structure.getWidth()).isEqualTo(350);
        dragVertically(pane.getSplit(left), top, top + 50);
        assertThat(left.getWeight()).isEqualTo(ToolWindow.DEFAULT_WEIGHT);
    }

    @Test
    @DisplayName("Asks for the room of the content and of the tool windows showing")
    void asksForTheRoomNeeded() {
        dock(left, leftIsland);
        dock(right, rightIsland);
        right.setVisible(false);

        assertThat(pane.minWidth(-1)).isEqualTo(IslandsPane.MIN_CONTENT_WIDTH);
        assertThat(pane.prefWidth(-1)).isEqualTo(IslandsPane.MIN_CONTENT_WIDTH + 300 + IslandsPane.GAP);
        assertThat(pane.minHeight(-1)).isZero();
        assertThat(pane.prefHeight(-1)).isZero();
    }

    @Test
    @DisplayName("Asks for the height of the content and of the tool windows at the bottom")
    void asksForTheHeightOfBottom() {
        ToolWindow bottom = toolWindow("bottom", ToolWindowAnchor.BOTTOM, 0);
        dock(bottom, new StackPane());
        content.setPrefHeight(300);

        assertThat(pane.prefHeight(-1)).isEqualTo(300 + ToolWindow.DEFAULT_HEIGHT + IslandsPane.GAP);
    }

    @Test
    @DisplayName("Lays out the tool windows at the bottom side by side, under the content and between the sides")
    void laysOutBottomSideBySide() {
        ToolWindow log = toolWindow("log", ToolWindowAnchor.BOTTOM, 0);
        ToolWindow problems = toolWindow("problems", ToolWindowAnchor.BOTTOM, 0);
        log.setHeight(200);
        Region logIsland = new StackPane();
        Region problemsIsland = new StackPane();
        dock(left, leftIsland);
        dock(log, logIsland);
        dock(problems, problemsIsland);
        layout(1000);

        assertThat(leftIsland.getBoundsInParent().getHeight()).isEqualTo(500);
        assertThat(content.getBoundsInParent()).satisfies(bounds -> {
            assertThat(bounds.getMinX()).isEqualTo(306);
            assertThat(bounds.getMaxX()).isEqualTo(1000);
            assertThat(bounds.getHeight()).isEqualTo(500 - 200 - IslandsPane.GAP);
        });
        assertThat(logIsland.getBoundsInParent()).satisfies(bounds -> {
            assertThat(bounds.getMinX()).isEqualTo(306);
            assertThat(bounds.getMinY()).isEqualTo(300);
            assertThat(bounds.getMaxY()).isEqualTo(500);
        });
        assertThat(problemsIsland.getBoundsInParent()).satisfies(bounds -> {
            assertThat(bounds.getMinX()).isEqualTo(logIsland.getBoundsInParent().getMaxX() + IslandsPane.GAP);
            assertThat(bounds.getMaxX()).isEqualTo(1000);
            assertThat(bounds.getHeight()).isEqualTo(200);
        });
        assertThat(pane.getSplit(log).getCursor()).isEqualTo(Cursor.H_RESIZE);
    }

    @Test
    @DisplayName("Resizes the bottom by the gap above it, within the room the content leaves")
    void resizesBottomByItsGap() {
        ToolWindow bottom = toolWindow("bottom", ToolWindowAnchor.BOTTOM, 0);
        dock(bottom, new StackPane());
        layout(1000);
        Node edge = pane.getEdge(ToolWindowAnchor.BOTTOM);

        assertThat(edge.getCursor()).isEqualTo(Cursor.V_RESIZE);
        dragVertically(edge, 257, 207);
        assertThat(bottom.getHeight()).isEqualTo(ToolWindow.DEFAULT_HEIGHT + 50);

        dragVertically(edge, 207, 0);
        assertThat(bottom.getHeight()).isEqualTo(500 - IslandsPane.MIN_CONTENT_HEIGHT - IslandsPane.GAP);

        dragVertically(edge, 0, 1000);
        assertThat(bottom.getHeight()).isEqualTo(ToolWindow.MIN_HEIGHT);
    }

    @Test
    @DisplayName("Lays out a tool window of a size set wrong at its size by default")
    void fallsBackOnWrongSizes() {
        dock(left, leftIsland);
        left.setWidth(Double.NaN);
        left.setWeight(-1);
        layout(1000);

        assertBounds(leftIsland, 0, Math.min(ToolWindow.DEFAULT_WIDTH, 1000 - IslandsPane.MIN_CONTENT_WIDTH
                - IslandsPane.GAP));
    }

    @Test
    @DisplayName("Lets an island undocked leave the pane, the gap after it with it")
    void undocksIslands() {
        dock(left, leftIsland);
        Node split = pane.getSplit(left);
        pane.undock(left);
        pane.undock(left);

        assertThat(pane.getChildrenUnmodifiable()).doesNotContain(leftIsland, split);
        assertThat(pane.getSplit(left)).isNull();
        assertThat(leftIsland.visibleProperty().isBound()).isFalse();
    }

    @Test
    @DisplayName("Lets a tool window undocked go, though the gap before it was dragged last")
    void letsToolWindowsUndockedGo() {
        ToolWindow structure = toolWindow("structure", ToolWindowAnchor.LEFT, 300);
        dock(left, leftIsland);
        dock(structure, new StackPane());
        layout(1000);
        Node split = pane.getSplit(left);
        double top = leftIsland.getBoundsInParent().getHeight();
        dragVertically(split, top, top + 50);

        WeakReference<ToolWindow> undocked = new WeakReference<>(structure);
        order.remove(structure);
        pane.undock(structure);
        structure = null;
        for (int attempt = 0; attempt < 10 && undocked.get() != null; attempt++) {
            System.gc();
        }
        assertThat(undocked.get()).isNull();
        double weight = left.getWeight();
        split.fireEvent(mouseEvent(MouseEvent.MOUSE_DRAGGED, 0, top));
        assertThat(left.getWeight()).isEqualTo(weight);
    }

    private static ToolWindow toolWindow(String id, ToolWindowAnchor anchor, double width) {
        ToolWindow.Builder builder = ToolWindow.builder(id, id, Icons.RECORDS, new StackPane()).anchor(anchor);
        if (width > 0) {
            builder.width(width);
        }
        return builder.build();
    }

    private void dock(ToolWindow toolWindow, Region island) {
        order.add(toolWindow);
        pane.dock(toolWindow, island);
    }

    private void layout(double width) {
        pane.resize(width, 500);
        pane.layout();
    }

    private void drag(Node divider, double fromX, double toX) {
        divider.fireEvent(mouseEvent(MouseEvent.MOUSE_PRESSED, fromX, 0));
        divider.fireEvent(mouseEvent(MouseEvent.MOUSE_DRAGGED, toX, 0));
        pane.layout();
    }

    private void dragVertically(Node divider, double fromY, double toY) {
        divider.fireEvent(mouseEvent(MouseEvent.MOUSE_PRESSED, 0, fromY));
        divider.fireEvent(mouseEvent(MouseEvent.MOUSE_DRAGGED, 0, toY));
        pane.layout();
    }

    private static MouseEvent mouseEvent(EventType<MouseEvent> type, double screenX, double screenY) {
        return new MouseEvent(type, 0, 0, screenX, screenY, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, false, false, false, null);
    }

    private static void assertBounds(Node node, double minX, double maxX) {
        Bounds bounds = node.getBoundsInParent();
        assertThat(bounds.getMinX()).isEqualTo(minX);
        assertThat(bounds.getMaxX()).isEqualTo(maxX);
        assertThat(bounds.getHeight()).isEqualTo(500);
    }
}
