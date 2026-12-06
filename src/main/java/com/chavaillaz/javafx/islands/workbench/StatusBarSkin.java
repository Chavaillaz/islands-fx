package com.chavaillaz.javafx.islands.workbench;

import static javafx.beans.binding.Bindings.bindContent;
import static javafx.beans.binding.Bindings.unbindContent;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import com.chavaillaz.javafx.islands.control.Breadcrumbs;
import com.chavaillaz.javafx.islands.internal.FillingSkin;

/**
 * The skin of a {@link StatusBar}: in a row, its path as {@link Breadcrumbs}, then its widgets at the end.
 */
final class StatusBarSkin extends FillingSkin<StatusBar> {

    private final Breadcrumbs<String> breadcrumbs = new Breadcrumbs<>();
    private final HBox widgets = new HBox();
    private final HBox row;

    StatusBarSkin(StatusBar statusBar) {
        super(statusBar);
        widgets.getStyleClass().add("status-widgets");
        widgets.setAlignment(Pos.CENTER_RIGHT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row = new HBox(breadcrumbs, spacer, widgets);
        row.setAlignment(Pos.CENTER_LEFT);
    }

    @Override
    public void install() {
        bindContent(breadcrumbs.getItems(), getSkinnable().getPath());
        bindContent(widgets.getChildren(), getSkinnable().getWidgets());
        getChildren().setAll(row);
    }

    @Override
    protected Node node() {
        return row;
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        unbindContent(breadcrumbs.getItems(), getSkinnable().getPath());
        unbindContent(widgets.getChildren(), getSkinnable().getWidgets());
        widgets.getChildren().clear();
        getChildren().remove(row);
        super.dispose();
    }
}
