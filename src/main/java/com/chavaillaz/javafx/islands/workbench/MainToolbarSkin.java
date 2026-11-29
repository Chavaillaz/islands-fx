package com.chavaillaz.javafx.islands.workbench;

import static javafx.beans.binding.Bindings.bindContent;
import static javafx.beans.binding.Bindings.unbindContent;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.scene.layout.HeaderBar;
import javafx.scene.layout.HeaderDragType;

import com.chavaillaz.javafx.islands.internal.FillingSkin;

/**
 * The skin of a {@link MainToolbar}: the header bar of the window, holding the items of the toolbar in a row on its
 * left, after the button of the main menu, in its middle and on its right.
 */
final class MainToolbarSkin extends FillingSkin<MainToolbar> {

    private final HeaderBar bar = new HeaderBar();
    private final HBox left = new HBox();
    private final HBox center = new HBox();
    private final HBox right = new HBox();

    MainToolbarSkin(MainToolbar toolbar) {
        super(toolbar);
        left.getStyleClass().addAll("toolbar-items", "toolbar-left");
        center.getStyleClass().addAll("toolbar-items", "toolbar-center");
        right.getStyleClass().addAll("toolbar-items", "toolbar-right");
        center.setAlignment(Pos.CENTER);
        // The room between the items moves the window as well, the items themselves handling their own clicks
        for (HBox items : new HBox[] {left, center, right}) {
            HeaderBar.setDragType(items, HeaderDragType.DRAGGABLE);
        }
        bar.setLeft(left);
        bar.setCenter(center);
        bar.setRight(right);
        registerListChangeListener(toolbar.getLeftItems(), change -> showLeft());
        registerChangeListener(toolbar.menuButtonProperty(), observable -> showLeft());
    }

    @Override
    public void install() {
        showLeft();
        bindContent(center.getChildren(), getSkinnable().getCenterItems());
        bindContent(right.getChildren(), getSkinnable().getRightItems());
        getChildren().setAll(bar);
    }

    @Override
    protected Node node() {
        return bar;
    }

    @Override
    public void dispose() {
        if (getSkinnable() == null) {
            return;
        }
        unbindContent(center.getChildren(), getSkinnable().getCenterItems());
        unbindContent(right.getChildren(), getSkinnable().getRightItems());
        left.getChildren().clear();
        center.getChildren().clear();
        right.getChildren().clear();
        getChildren().remove(bar);
        super.dispose();
    }

    private void showLeft() {
        List<Node> items = new ArrayList<>();
        Node menuButton = getSkinnable().menuButtonProperty().get();
        if (menuButton != null) {
            items.add(menuButton);
        }
        items.addAll(getSkinnable().getLeftItems());
        left.getChildren().setAll(items);
    }
}
