package com.chavaillaz.javafx.islands.control;

import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Skin;
import javafx.scene.layout.VBox;
import javafx.util.Subscription;

import org.jspecify.annotations.Nullable;

/**
 * The skin of a {@link Popover}: its title over its content, in a column carrying the style classes of the popover.
 */
final class PopoverSkin implements Skin<Popover> {

    /** The gap between the title and the content, in pixels. */
    static final double SPACING = 8;

    private final Popover popover;
    private final Label title = new Label();
    private final VBox column = new VBox(SPACING);
    private final ListChangeListener<String> followStyleClasses = change -> showStyleClasses();
    private Subscription contentFollowing = Subscription.EMPTY;

    PopoverSkin(Popover popover) {
        this.popover = popover;
        title.getStyleClass().add("popover-title");
        title.setMnemonicParsing(false);
        title.setWrapText(true);
        title.textProperty().bind(popover.titleProperty());
        title.visibleProperty().bind(title.textProperty().isNotEmpty());
        title.managedProperty().bind(title.visibleProperty());
    }

    @Override
    public void install() {
        showStyleClasses();
        popover.getStyleClass().addListener(followStyleClasses);
        contentFollowing = popover.contentProperty().subscribe(this::showContent);
    }

    @Override
    public Popover getSkinnable() {
        return popover;
    }

    @Override
    public Node getNode() {
        return column;
    }

    @Override
    public void dispose() {
        popover.getStyleClass().removeListener(followStyleClasses);
        contentFollowing.unsubscribe();
        title.textProperty().unbind();
        column.getChildren().clear();
    }

    private void showStyleClasses() {
        column.getStyleClass().setAll(popover.getStyleClass());
    }

    private void showContent(@Nullable Node content) {
        if (content == null) {
            column.getChildren().setAll(title);
        } else {
            column.getChildren().setAll(title, content);
        }
    }
}
