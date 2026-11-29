package com.chavaillaz.javafx.islands.control;

import static javafx.collections.FXCollections.observableArrayList;

import javafx.beans.DefaultProperty;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;

/**
 * Toggle buttons joined in a row, one of them selected, such as the ways a list can show its items: selecting a button
 * leaves the one selected before, and clicking the one selected keeps it selected.
 * <p>
 * Its buttons share its toggle group while they stand in it, and the arrow keys move the selection along them. It
 * carries the style class {@code segmented-button}, the one selected standing out as a selected tab does. An FXML file
 * declares its buttons as its children, {@code <SegmentedButton><ToggleButton text="List"/></SegmentedButton>}.
 */
@DefaultProperty("buttons")
public final class SegmentedButton extends Control {

    private final ObservableList<ToggleButton> buttons = observableArrayList();
    private final ToggleGroup toggleGroup = new ToggleGroup();

    /**
     * Creates a row of no button yet.
     */
    public SegmentedButton() {
        getStyleClass().add("segmented-button");
        buttons.addListener((ListChangeListener<ToggleButton>) change -> {
            while (change.next()) {
                change.getRemoved().stream()
                        .filter(button -> !buttons.contains(button))
                        .forEach(button -> button.setToggleGroup(null));
                change.getAddedSubList().forEach(button -> button.setToggleGroup(toggleGroup));
            }
        });
        // The button selected stays so when clicked again, as a radio button does
        toggleGroup.selectedToggleProperty().subscribe((previous, current) -> {
            if (current == null && previous instanceof ToggleButton button && buttons.contains(button)) {
                button.setSelected(true);
            }
        });
    }

    /**
     * Creates a row of buttons.
     *
     * @param buttons the buttons, from the first to the last
     */
    public SegmentedButton(ToggleButton... buttons) {
        this();
        this.buttons.addAll(buttons);
    }

    /**
     * Gives the buttons of the row.
     *
     * @return the modifiable list of the buttons, from the first to the last
     */
    public ObservableList<ToggleButton> getButtons() {
        return buttons;
    }

    /**
     * Gives the group of the buttons, which tells the one selected.
     *
     * @return the toggle group
     */
    public ToggleGroup getToggleGroup() {
        return toggleGroup;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new SegmentedButtonSkin(this);
    }
}
