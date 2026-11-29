package com.chavaillaz.javafx.islands.control;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.util.Base64;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Popover")
class PopoverTest {

    private static final Rectangle2D SCREEN = new Rectangle2D(0, 0, 1000, 800);

    private final Stage stage = new Stage();
    private final Popover popover = new Popover();

    @AfterEach
    void hideWindows() {
        popover.hide();
        stage.hide();
    }

    private Button shownOwner() {
        Button owner = new Button("Details");
        stage.setScene(new Scene(new StackPane(owner), 400, 300));
        stage.show();
        return owner;
    }

    @Test
    @DisplayName("Shows its title over its content, below its owner and aligned with its start")
    void showsBelowOwner() {
        Button owner = shownOwner();
        Label content = new Label("Ada Lovelace");
        popover.setContent(content);
        popover.setTitle("Customer");
        popover.show(owner);
        Bounds bounds = owner.localToScreen(owner.getLayoutBounds());

        assertThat(popover.isShowing()).isTrue();
        assertThat(popover.getAnchorX()).isEqualTo(bounds.getMinX());
        assertThat(popover.getAnchorY()).isEqualTo(bounds.getMaxY() + Popover.GAP);
        Node root = popover.getSkin().getNode();
        assertThat(root.getStyleClass()).contains("popover");
        assertThat(((Label) root.lookup(".popover-title")).getText()).isEqualTo("Customer");
        assertThat(content.getParent()).isSameAs(root);
        assertThat(popover.getContent()).isSameAs(content);
        assertThat(popover.getTitle()).isEqualTo("Customer");
        popover.titleProperty().set(null);
        assertThat(popover.getTitle()).isEmpty();
    }

    @Test
    @DisplayName("Takes the stylesheets of the window of its owner, as a menu does")
    void takesStylesheetsOfOwner() {
        Button owner = shownOwner();
        stage.getScene().getStylesheets().add("feature.css");
        popover.show(owner);

        assertThat(popover.getScene().getStylesheets()).containsExactly("feature.css");
    }

    @Test
    @DisplayName("Measures a content given while hidden as it shows, styled, to stand above its owner")
    void measuresContentGivenWhileHidden() {
        Button owner = shownOwner();
        stage.getScene().getStylesheets().add("data:text/css;base64," + Base64.getEncoder()
                .encodeToString(".padded { -fx-padding: 40; }".getBytes(UTF_8)));
        popover.setSide(Side.TOP);
        popover.setContent(padded("First"));
        popover.show(owner);
        double above = popover.getAnchorY();
        popover.hide();

        popover.setContent(padded("Second"));
        popover.show(owner);
        assertThat(popover.getAnchorY()).isEqualTo(above);
    }

    private static Label padded(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("padded");
        return label;
    }

    @Test
    @DisplayName("Shows on the opposite side of its owner when the screen has no room on its side")
    void flipsWithoutRoom() {
        Bounds nearBottom = new BoundingBox(100, 760, 80, 24);
        assertThat(popover.position(nearBottom, 200, 100, SCREEN)).isEqualTo(new Point2D(100, 760 - Popover.GAP - 100));

        popover.setSide(Side.RIGHT);
        Bounds nearRight = new BoundingBox(900, 100, 80, 24);
        assertThat(popover.position(nearRight, 200, 100, SCREEN)).isEqualTo(new Point2D(900 - Popover.GAP - 200, 100));

        popover.setSide(Side.TOP);
        Bounds roomless = new BoundingBox(100, 10, 80, 780);
        assertThat(popover.position(roomless, 200, 100, SCREEN)).isEqualTo(new Point2D(100, 10 - Popover.GAP - 100));

        popover.setSide(Side.LEFT);
        Bounds middle = new BoundingBox(500, 400, 80, 24);
        assertThat(popover.position(middle, 200, 100, SCREEN)).isEqualTo(new Point2D(500 - Popover.GAP - 200, 400));
    }

    @Test
    @DisplayName("Shows below its owner unless told otherwise, or while its side is missing")
    void showsBelowUnlessTold() {
        assertThat(popover.getSide()).isEqualTo(Side.BOTTOM);
        popover.sideProperty().set(null);
        assertThat(popover.getSide()).isEqualTo(Side.BOTTOM);
        assertThat(popover.isAutoHide()).isTrue();
        assertThat(popover.isHideOnEscape()).isTrue();
    }

    @Test
    @DisplayName("Refuses to show next to a node standing in no window showing")
    void refusesOwnerOutOfWindow() {
        Button owner = new Button("Details");
        assertThatIllegalStateException().isThrownBy(() -> popover.show(owner));

        new Scene(new StackPane(owner));
        assertThatIllegalStateException().isThrownBy(() -> popover.show(owner));
    }

    @Test
    @DisplayName("Follows its content and title once shown, its title taking no room while empty")
    void followsContent() {
        Button owner = shownOwner();
        popover.setContent(new Label("First"));
        popover.show(owner);
        Label second = new Label("Second");
        popover.setContent(second);

        Node root = popover.getSkin().getNode();
        assertThat(second.getParent()).isSameAs(root);
        assertThat(root.lookup(".popover-title").isManaged()).isFalse();
        popover.setContent(null);
        assertThat(second.getParent()).isNull();
        popover.getStyleClass().add("details");
        assertThat(root.getStyleClass()).contains("popover", "details");
    }
}
