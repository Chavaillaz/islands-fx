package com.chavaillaz.javafx.islands.control;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;

import com.chavaillaz.javafx.islands.internal.FillingSkin;

/**
 * The skin of a {@link SegmentedButton}: its buttons in a row, as wide as their texts need, which the segmented button
 * grows no wider than.
 */
final class SegmentedButtonSkin extends FillingSkin<SegmentedButton> {

    /** The gap between two buttons, in pixels. */
    static final double SPACING = 2;

    private final HBox row = new HBox(SPACING);

    SegmentedButtonSkin(SegmentedButton segmentedButton) {
        super(segmentedButton);
        row.setAlignment(Pos.CENTER_LEFT);
        registerListChangeListener(segmentedButton.getButtons(), change -> showButtons());
    }

    @Override
    public void install() {
        showButtons();
        getChildren().setAll(row);
    }

    @Override
    protected Node node() {
        return row;
    }

    /**
     * Grows no wider than its buttons need, as a button: {@inheritDoc}
     */
    @Override
    protected double computeMaxWidth(double height, double top, double right, double bottom, double left) {
        return computePrefWidth(height, top, right, bottom, left);
    }

    /**
     * Grows no higher than its buttons need, as a button: {@inheritDoc}
     */
    @Override
    protected double computeMaxHeight(double width, double top, double right, double bottom, double left) {
        return computePrefHeight(width, top, right, bottom, left);
    }

    @Override
    public void dispose() {
        row.getChildren().clear();
        getChildren().remove(row);
        super.dispose();
    }

    private void showButtons() {
        row.getChildren().setAll(getSkinnable().getButtons());
    }
}
