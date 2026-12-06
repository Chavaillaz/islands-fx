package com.chavaillaz.javafx.islands.control;

import static java.util.Objects.requireNonNullElse;
import static javafx.collections.FXCollections.observableArrayList;

import java.util.function.Function;
import java.util.function.ObjIntConsumer;
import javafx.beans.DefaultProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.WritableValue;
import javafx.collections.ObservableList;
import javafx.css.StyleableProperty;
import javafx.scene.control.Control;
import javafx.scene.control.Skin;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.icon.Icon;

/**
 * The path leading to what a view shows, such as the folders above a file: each item after the one before, separated
 * by chevrons, the last one standing for the view itself. Given a {@link #onNavigateProperty() handler}, a click on
 * another item tells the application to go there; without one, the items are only shown.
 * <p>
 * Short of room, the items between the first and the last ones are hidden behind a button listing them in a menu,
 * from the second one on. The control carries the style class {@code breadcrumbs}, its items {@code breadcrumb}, the
 * last one with the pseudo-class {@code :current}, the separators {@code breadcrumb-separator} and the button of the
 * hidden items {@code breadcrumb-overflow}. An FXML file declares the items as its children.
 *
 * @param <T> the type of the items
 */
@DefaultProperty("items")
public final class Breadcrumbs<T> extends Control {

    private final ObservableList<T> items = observableArrayList();
    private final ObjectProperty<Function<? super T, String>> textFactory =
            new SimpleObjectProperty<>(this, "textFactory", String::valueOf);
    private final ObjectProperty<@Nullable Function<? super T, @Nullable Icon>> iconFactory =
            new SimpleObjectProperty<>(this, "iconFactory");
    private final ObjectProperty<@Nullable ObjIntConsumer<? super T>> onNavigate =
            new SimpleObjectProperty<>(this, "onNavigate");

    /**
     * Creates a path of no item yet.
     */
    public Breadcrumbs() {
        getStyleClass().add("breadcrumbs");
        // Takes no focus, as a toolbar: given as a style, so that a stylesheet can still change it
        WritableValue<Boolean> focusTraversable = focusTraversableProperty();
        ((StyleableProperty<Boolean>) focusTraversable).applyStyle(null, Boolean.FALSE);
    }

    /**
     * Gives the items of the path.
     *
     * @return the modifiable list of the items, from the first one to the one the view shows
     */
    public ObservableList<T> getItems() {
        return items;
    }

    /**
     * Gives how the text of an item is made.
     *
     * @return the property of the function giving the text of an item, {@link String#valueOf(Object)} unless told
     *         otherwise, or while {@code null}
     */
    public ObjectProperty<Function<? super T, String>> textFactoryProperty() {
        return textFactory;
    }

    /**
     * Gives how the text of an item is made.
     *
     * @return the function giving the text of an item
     */
    public Function<? super T, String> getTextFactory() {
        return requireNonNullElse(textFactory.get(), String::valueOf);
    }

    /**
     * Changes how the text of an item is made.
     *
     * @param textFactory the function giving the text of an item
     */
    public void setTextFactory(Function<? super T, String> textFactory) {
        this.textFactory.set(textFactory);
    }

    /**
     * Gives how the icon of an item is chosen.
     *
     * @return the property of the function giving the icon of an item, holding {@code null} for items without icon
     */
    public ObjectProperty<@Nullable Function<? super T, @Nullable Icon>> iconFactoryProperty() {
        return iconFactory;
    }

    /**
     * Gives how the icon of an item is chosen.
     *
     * @return the function giving the icon of an item, or {@code null} for items without icon
     */
    public @Nullable Function<? super T, @Nullable Icon> getIconFactory() {
        return iconFactory.get();
    }

    /**
     * Changes how the icon of an item is chosen.
     *
     * @param iconFactory the function giving the icon of an item, which may give {@code null}, or {@code null} for
     *                    items without icon
     */
    public void setIconFactory(@Nullable Function<? super T, @Nullable Icon> iconFactory) {
        this.iconFactory.set(iconFactory);
    }

    /**
     * Gives what is done once the user chooses an item before the last one, such as showing it. The handler is given
     * the item and its index, which tells apart equal items, such as two folders of the same name. The items stay as
     * they are: the application changes them. Without a handler, the items cannot be chosen.
     *
     * @return the property of the handler, holding {@code null} for none
     */
    public ObjectProperty<@Nullable ObjIntConsumer<? super T>> onNavigateProperty() {
        return onNavigate;
    }

    /**
     * Gives what is done once the user chooses an item before the last one.
     *
     * @return the handler, given the item chosen and its index, or {@code null} for none
     */
    public @Nullable ObjIntConsumer<? super T> getOnNavigate() {
        return onNavigate.get();
    }

    /**
     * Changes what is done once the user chooses an item before the last one.
     *
     * @param handler the handler, given the item chosen and its index, or {@code null} for none
     */
    public void setOnNavigate(@Nullable ObjIntConsumer<? super T> handler) {
        onNavigate.set(handler);
    }

    @Override
    protected Skin<?> createDefaultSkin() {
        return new BreadcrumbsSkin<>(this);
    }

    /**
     * Takes no focus: {@inheritDoc}
     */
    @Override
    protected Boolean getInitialFocusTraversable() {
        return Boolean.FALSE;
    }

    /**
     * Tells the handler the user chose an item.
     */
    void navigate(int index) {
        ObjIntConsumer<? super T> handler = getOnNavigate();
        if (handler != null) {
            handler.accept(items.get(index), index);
        }
    }
}
