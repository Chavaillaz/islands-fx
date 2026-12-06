package com.chavaillaz.javafx.islands.workbench;

import static javafx.collections.FXCollections.observableArrayList;

import javafx.beans.value.WritableValue;
import javafx.collections.ObservableList;
import javafx.css.StyleableProperty;
import javafx.scene.Node;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;

/**
 * The bar along the bottom of the window: the path to what the window shows on the left, as
 * {@link com.chavaillaz.javafx.islands.control.Breadcrumbs breadcrumbs}, and the widgets telling how things stand on
 * the right.
 * <p>
 * It carries the style class {@code status-bar}, its path those of the breadcrumbs, and the group of its widgets
 * {@code status-widgets}. The workbench creates its own, which the application fills from its code.
 */
public final class StatusBar extends Control {

    private final ObservableList<String> path = observableArrayList();
    private final ObservableList<Node> widgets = observableArrayList();

    /**
     * Creates a status bar showing no path and no widget yet.
     */
    public StatusBar() {
        getStyleClass().add("status-bar");
        // Takes no focus, as a label: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
    }

    /**
     * Gives the path to what the window shows, each element shown as a breadcrumb.
     *
     * @return the modifiable list of the elements, from the widest to the narrowest
     */
    public ObservableList<String> getPath() {
        return path;
    }

    /**
     * Gives the widgets of the status bar.
     *
     * @return the modifiable list of the widgets, from left to right
     */
    public ObservableList<Node> getWidgets() {
        return widgets;
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new StatusBarSkin(this);
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }
}
