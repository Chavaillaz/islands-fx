package com.chavaillaz.javafx.islands.control;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.FillingSkin;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The skin of a {@link Banner}: in a row, the icon of its tone, its text taking the room left, the links to its
 * actions, then the button closing it, shown while the banner can be closed.
 */
final class BannerSkin extends FillingSkin<Banner> {

    /** The gap between the parts of the row, in pixels. */
    static final double SPACING = 8;

    private final IconView icon = new IconView();
    private final Label text = new Label();
    private final HBox links = new HBox(SPACING);
    private final Button close = new Button(Texts.get("close"));
    private final HBox row = new HBox(SPACING, icon, text, links, close);

    BannerSkin(Banner banner) {
        super(banner);
        icon.getStyleClass().add("banner-icon");
        text.getStyleClass().add("banner-text");
        text.setWrapText(true);
        text.setMnemonicParsing(false);
        text.textProperty().bind(banner.textProperty());
        text.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(text, Priority.ALWAYS);
        links.setAlignment(Pos.CENTER_LEFT);
        ActionButtons.decorate(close, Icons.CLOSE);
        close.getStyleClass().add("banner-close");
        close.setOnAction(event -> banner.close());
        close.visibleProperty().bind(banner.closableProperty());
        close.managedProperty().bind(close.visibleProperty());
        row.setAlignment(Pos.CENTER_LEFT);
        registerChangeListener(banner.toneProperty(), observable -> showTone());
        registerListChangeListener(banner.getActions(), change -> showActions());
    }

    @Override
    public void install() {
        showTone();
        showActions();
        getChildren().setAll(row);
    }

    @Override
    protected Node node() {
        return row;
    }

    @Override
    public void dispose() {
        text.textProperty().unbind();
        close.visibleProperty().unbind();
        getChildren().remove(row);
        super.dispose();
    }

    private void showTone() {
        icon.setIcon(getSkinnable().getTone().icon());
    }

    private void showActions() {
        links.getChildren().setAll(getSkinnable().getActions().stream().map(BannerSkin::link).toList());
        links.setVisible(!links.getChildren().isEmpty());
        links.setManaged(links.isVisible());
    }

    private static Hyperlink link(Action action) {
        Hyperlink link = new Hyperlink();
        link.textProperty().bind(action.textProperty());
        link.getStyleClass().add("banner-action");
        link.setMnemonicParsing(false);
        link.disableProperty().bind(action.disabledProperty());
        link.setOnAction(event -> action.perform());
        return link;
    }
}
