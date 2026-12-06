package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Breadcrumbs")
class BreadcrumbsTest {

    private final Stage stage = new Stage();
    private final Breadcrumbs<String> breadcrumbs = new Breadcrumbs<>();
    private final List<String> chosen = new ArrayList<>();

    BreadcrumbsTest() {
        breadcrumbs.getItems().setAll("Orders", "2026", "November", "SO-10042");
        breadcrumbs.setOnNavigate((item, index) -> chosen.add(index + ":" + item));
    }

    @AfterEach
    void hideWindow() {
        stage.hide();
    }

    @SuppressWarnings("unchecked")
    private BreadcrumbsSkin<String> layOut(double width) {
        StackPane root = new StackPane(breadcrumbs);
        breadcrumbs.setMaxWidth(width);
        stage.setScene(new Scene(root, width, 60));
        stage.show();
        root.applyCss();
        root.layout();
        return (BreadcrumbsSkin<String>) breadcrumbs.getSkin();
    }

    private List<Labeled> shownCrumbs() {
        return breadcrumbs.getChildrenUnmodifiable().stream()
                .filter(node -> node.getStyleClass().equals(List.of("breadcrumb")) && node.isVisible())
                .map(Labeled.class::cast)
                .sorted((first, second) -> Double.compare(first.getLayoutX(), second.getLayoutX()))
                .toList();
    }

    @Test
    @DisplayName("Shows its items in a row, a chevron between each, the last one as the current one")
    void showsItemsInRow() {
        layOut(600);

        List<Labeled> crumbs = shownCrumbs();
        assertThat(crumbs).extracting(Labeled::getText).containsExactly("Orders", "2026", "November", "SO-10042");
        assertThat(crumbs.subList(0, 3)).allMatch(Button.class::isInstance);
        assertThat(crumbs.getLast()).isInstanceOf(Label.class);
        assertThat(crumbs.getLast().getPseudoClassStates()).contains(PseudoClass.getPseudoClass("current"));
        assertThat(breadcrumbs.getChildrenUnmodifiable())
                .filteredOn(node -> node.getStyleClass().contains("breadcrumb-separator") && node.isVisible())
                .hasSize(3);
        assertThat(breadcrumbs.getStyleClass()).contains("breadcrumbs");
        assertThat(breadcrumbs.isFocusTraversable()).isFalse();
    }

    @Test
    @DisplayName("Tells the application the item chosen and its index, leaving the items as they are")
    void tellsItemChosen() {
        layOut(600);

        ((Button) shownCrumbs().get(1)).fire();

        assertThat(chosen).containsExactly("1:2026");
        assertThat(breadcrumbs.getItems()).hasSize(4);
    }

    @Test
    @DisplayName("Tells apart equal items by their index")
    void tellsApartEqualItems() {
        breadcrumbs.getItems().setAll("user", "projects", "user", "notes");
        layOut(600);

        ((Button) shownCrumbs().get(2)).fire();
        ((Button) shownCrumbs().get(0)).fire();

        assertThat(chosen).containsExactly("2:user", "0:user");
    }

    @Test
    @DisplayName("Hides the items after the first one behind a button listing them, short of room")
    void hidesItemsShortOfRoom() {
        breadcrumbs.getItems().setAll("Orders", "Archived orders of 2026", "November", "Express", "SO-10042");
        layOut(600);
        BreadcrumbsSkin<String> skin = layOut(breadcrumbs.prefWidth(-1) - 30);

        assertThat(skin.getOverflow().isVisible()).isTrue();
        assertThat(shownCrumbs()).extracting(Labeled::getText)
                .containsExactly("Orders", "November", "Express", "SO-10042");
        assertThat(skin.getOverflow().getLayoutX()).isGreaterThan(shownCrumbs().getFirst().getLayoutX())
                .isLessThan(shownCrumbs().get(1).getLayoutX());

        skin.getOverflow().fire();
        assertThat(skin.getOverflowMenu().getItems()).extracting(MenuItem::getText)
                .containsExactly("Archived orders of 2026");
        skin.getOverflowMenu().getItems().getFirst().fire();
        assertThat(chosen).containsExactly("1:Archived orders of 2026");
        skin.getOverflowMenu().hide();
    }

    @Test
    @DisplayName("Only shows its items without a handler to tell of the item chosen")
    void onlyShowsItemsWithoutHandler() {
        breadcrumbs.setOnNavigate(null);
        BreadcrumbsSkin<String> skin = layOut(120);

        assertThat(shownCrumbs()).allMatch(Label.class::isInstance);
        skin.getOverflow().fire();
        assertThat(skin.getOverflowMenu().getItems()).isNotEmpty().allMatch(MenuItem::isDisable);
        skin.getOverflowMenu().hide();
    }

    @Test
    @DisplayName("Keeps the first and the last items however narrow")
    void keepsFirstAndLastItems() {
        BreadcrumbsSkin<String> skin = layOut(120);

        assertThat(shownCrumbs()).extracting(Labeled::getText).containsExactly("Orders", "SO-10042");
        assertThat(skin.getOverflow().isVisible()).isTrue();
        Labeled last = shownCrumbs().getLast();
        assertThat(last.getLayoutX() + last.getWidth()).isLessThanOrEqualTo(120);
    }

    @Test
    @DisplayName("Shows the texts and icons its factories give")
    void showsTextsAndIconsOfFactories() {
        layOut(600);
        breadcrumbs.setTextFactory(item -> item.toUpperCase());
        breadcrumbs.setIconFactory(item -> item.startsWith("SO-") ? Icons.RECORD : Icons.FOLDER);
        breadcrumbs.applyCss();
        breadcrumbs.layout();

        assertThat(shownCrumbs()).extracting(Labeled::getText).contains("ORDERS", "SO-10042");
        assertThat(shownCrumbs()).extracting(crumb -> ((IconView) crumb.getGraphic()).getIcon())
                .containsExactly(Icons.FOLDER, Icons.FOLDER, Icons.FOLDER, Icons.RECORD);
        breadcrumbs.textFactoryProperty().set(null);
        assertThat(breadcrumbs.getTextFactory().apply("x")).isEqualTo("x");
    }

    @Test
    @DisplayName("Follows the items as they change")
    void followsItems() {
        layOut(600);

        breadcrumbs.getItems().remove(3);
        breadcrumbs.applyCss();
        breadcrumbs.layout();

        assertThat(shownCrumbs()).extracting(Labeled::getText).containsExactly("Orders", "2026", "November");
        assertThat(shownCrumbs().getLast()).isInstanceOf(Label.class);
        breadcrumbs.getItems().clear();
        breadcrumbs.layout();
        assertThat(breadcrumbs.getChildrenUnmodifiable()).filteredOn(Node::isVisible).isEmpty();
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        layOut(600);

        breadcrumbs.setSkin(new BreadcrumbsSkin<>(breadcrumbs));

        assertThat(breadcrumbs.getChildrenUnmodifiable())
                .filteredOn(node -> node.getStyleClass().contains("breadcrumb-overflow")).hasSize(1);
        assertThat(breadcrumbs.getChildrenUnmodifiable())
                .filteredOn(node -> node.getStyleClass().equals(List.of("breadcrumb"))).hasSize(4);
    }
}
