package com.chavaillaz.javafx.islands.control;

import javafx.geometry.HPos;
import javafx.geometry.VPos;
import javafx.scene.control.skin.TextFieldSkin;

import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

/**
 * The skin of a {@link TimeField}: the one of a text field after a clock, as far from the text as the magnifier of a
 * {@link SearchField}.
 * <p>
 * The clock is laid out by the skin itself, left out of the children the size of the field is measured from, which
 * would otherwise widen the field at each layout.
 */
final class TimeFieldSkin extends TextFieldSkin {

    private final IconView icon = new IconView(Icons.CLOCK);

    TimeFieldSkin(TimeField field) {
        super(field);
        icon.getStyleClass().add("time-field-icon");
        icon.setManaged(false);
    }

    @Override
    public void install() {
        super.install();
        getChildren().add(icon);
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        getChildren().remove(icon);
        super.dispose();
    }

    @Override
    protected void layoutChildren(double x, double y, double width, double height) {
        double before = iconWidth();
        super.layoutChildren(x + before, y, Math.max(0, width - before), height);
        layoutInArea(icon, x, y, before - SearchFieldSkin.GAP, height, 0, HPos.CENTER, VPos.CENTER);
    }

    @Override
    protected double computePrefWidth(double height, double top, double right, double bottom, double left) {
        return super.computePrefWidth(height, top, right, bottom, left) + iconWidth();
    }

    @Override
    protected double computeMinWidth(double height, double top, double right, double bottom, double left) {
        return left + iconWidth() + right;
    }

    private double iconWidth() {
        return snapSizeX(icon.prefWidth(-1)) + SearchFieldSkin.GAP;
    }
}
