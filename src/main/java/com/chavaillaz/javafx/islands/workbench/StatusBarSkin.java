package com.chavaillaz.javafx.islands.workbench;

import static javafx.beans.binding.Bindings.bindContent;
import static javafx.beans.binding.Bindings.unbindContent;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.FillingSkin;

/**
 * The skin of a {@link StatusBar}: in a row, its breadcrumbs separated by chevrons, then its widgets at the end.
 */
final class StatusBarSkin extends FillingSkin<StatusBar> {

    private final HBox breadcrumbs = new HBox();
    private final HBox widgets = new HBox();
    private final HBox row;

    StatusBarSkin(StatusBar statusBar) {
        super(statusBar);
        breadcrumbs.getStyleClass().add("breadcrumbs");
        breadcrumbs.setAlignment(Pos.CENTER_LEFT);
        widgets.getStyleClass().add("status-widgets");
        widgets.setAlignment(Pos.CENTER_RIGHT);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        row = new HBox(breadcrumbs, spacer, widgets);
        row.setAlignment(Pos.CENTER_LEFT);
        registerListChangeListener(statusBar.getPath(), change -> showPath());
    }

    @Override
    public void install() {
        showPath();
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
        unbindContent(widgets.getChildren(), getSkinnable().getWidgets());
        widgets.getChildren().clear();
        getChildren().remove(row);
        super.dispose();
    }

    private void showPath() {
        List<Node> nodes = new ArrayList<>();
        for (String element : getSkinnable().getPath()) {
            if (!nodes.isEmpty()) {
                IconView separator = new IconView(Icons.CHEVRON_RIGHT);
                separator.getStyleClass().add("breadcrumb-separator");
                nodes.add(separator);
            }
            Label breadcrumb = new Label(element);
            breadcrumb.getStyleClass().add("breadcrumb");
            breadcrumb.setMnemonicParsing(false);
            nodes.add(breadcrumb);
        }
        breadcrumbs.getChildren().setAll(nodes);
    }
}
