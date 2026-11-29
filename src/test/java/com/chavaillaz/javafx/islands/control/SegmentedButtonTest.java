package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;

import javafx.scene.Scene;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;

@ExtendWith(JavaFxExtension.class)
@DisplayName("SegmentedButton")
class SegmentedButtonTest {

    private final ToggleButton list = new ToggleButton("List");
    private final ToggleButton grid = new ToggleButton("Grid");
    private final SegmentedButton segmented = new SegmentedButton(list, grid);

    @Test
    @DisplayName("Selects one button at a time, the one selected staying so when clicked again")
    void selectsOneButton() {
        assertThat(segmented.getStyleClass()).contains("segmented-button");
        assertThat(list.getToggleGroup()).isSameAs(segmented.getToggleGroup());

        list.fire();
        grid.fire();
        assertThat(grid.isSelected()).isTrue();
        assertThat(list.isSelected()).isFalse();

        grid.fire();
        assertThat(grid.isSelected()).isTrue();
        assertThat(segmented.getToggleGroup().getSelectedToggle()).isSameAs(grid);
    }

    @Test
    @DisplayName("Lets a button removed leave its group, the selection with it")
    void releasesButtonRemoved() {
        grid.setSelected(true);
        segmented.getButtons().remove(grid);

        assertThat(grid.getToggleGroup()).isNull();
        assertThat(grid.isSelected()).isTrue();
        assertThat(segmented.getToggleGroup().getSelectedToggle()).isNull();
        segmented.getButtons().setAll(list, grid);
        assertThat(grid.getToggleGroup()).isSameAs(segmented.getToggleGroup());
    }

    @Test
    @DisplayName("Shows its buttons in a row, following them as they change")
    void showsButtonsInRow() {
        new Scene(new StackPane(segmented));
        segmented.applyCss();
        HBox row = (HBox) segmented.getChildrenUnmodifiable().getFirst();
        assertThat(segmented.getSkin()).isInstanceOf(SegmentedButtonSkin.class);
        assertThat(row.getChildren()).containsExactly(list, grid);

        ToggleButton table = new ToggleButton("Table");
        segmented.getButtons().add(table);
        assertThat(row.getChildren()).containsExactly(list, grid, table);

        assertThat(segmented.maxWidth(-1)).isEqualTo(segmented.prefWidth(-1));
        assertThat(segmented.maxHeight(-1)).isEqualTo(segmented.prefHeight(-1));

        segmented.setSkin(new SegmentedButtonSkin(segmented));
        assertThat(segmented.getChildrenUnmodifiable()).hasSize(1);
        assertThat(list.getParent()).isSameAs(segmented.getChildrenUnmodifiable().getFirst());
    }
}
