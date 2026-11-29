package com.chavaillaz.fx.islands.workbench;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.WritableValue;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.css.StyleableProperty;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;
import org.jspecify.annotations.Nullable;

/**
 * The toolbar along the top of the window: the widgets naming what the window shows on the left, those of the middle,
 * such as a search, centered in the window, and the actions applying to the whole window on the right.
 * <p>
 * It stands in the title bar of a window of the {@link javafx.stage.StageStyle#EXTENDED extended} style, beside the
 * buttons of the operating system, its skin being the header bar of the window: dragging its free room moves the
 * window. It carries the style class {@code main-toolbar}, and its groups of items {@code toolbar-items}. An FXML file
 * declares its items as those of its lists, {@code <MainToolbar><leftItems><TitleWidget/></leftItems></MainToolbar>}.
 */
public final class MainToolbar extends Control {

    /** The height of the toolbar in pixels, which the buttons of the operating system are given as well. */
    public static final double HEIGHT = 40;

    /** The size of the icons of the buttons of the toolbar, in pixels. */
    public static final double ICON_SIZE = 20;

    private final ObservableList<Node> leftItems = FXCollections.observableArrayList();
    private final ObservableList<Node> centerItems = FXCollections.observableArrayList();
    private final ObservableList<Node> rightItems = FXCollections.observableArrayList();
    private final ObjectProperty<@Nullable Node> menuButton = new SimpleObjectProperty<>(this, "menuButton");

    /**
     * Creates a toolbar holding no item yet.
     */
    public MainToolbar() {
        getStyleClass().add("main-toolbar");
        // Takes no focus, as a label: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
        setMinHeight(HEIGHT);
        setPrefHeight(HEIGHT);
    }

    /**
     * Gives the items on the left of the toolbar, which name what the window shows, after the button of the main menu
     * where the toolbar holds it, which stands out of the list.
     *
     * @return the modifiable list of the items, from left to right
     */
    public ObservableList<Node> getLeftItems() {
        return leftItems;
    }

    /**
     * Gives the items in the middle of the toolbar, centered in the window while the room allows, such as a search.
     *
     * @return the modifiable list of the items, from left to right
     */
    public ObservableList<Node> getCenterItems() {
        return centerItems;
    }

    /**
     * Gives the items on the right of the toolbar, which apply to the whole window.
     *
     * @return the modifiable list of the items, from left to right
     */
    public ObservableList<Node> getRightItems() {
        return rightItems;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new MainToolbarSkin(this);
    }

    /**
     * Gives the button of the main menu, standing before the items on the left while the workbench gives one.
     */
    ObjectProperty<@Nullable Node> menuButtonProperty() {
        return menuButton;
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }
}
