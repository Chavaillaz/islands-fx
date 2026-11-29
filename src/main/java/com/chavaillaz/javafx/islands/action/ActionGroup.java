package com.chavaillaz.javafx.islands.action;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import java.util.ArrayList;
import java.util.List;
import javafx.beans.DefaultProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ModifiableObservableListBase;
import javafx.collections.ObservableList;

/**
 * Elements shown together and in order, as a menu: a menu of the menu bar, a submenu within another group, or the menu
 * of a dropdown button.
 * <p>
 * Its text and elements can change, such as a group listing the files opened lately, and the menus and buttons showing
 * it follow them. An FXML file declares its elements as its children.
 */
@DefaultProperty("elements")
public final class ActionGroup implements ActionElement {

    private final StringProperty text = new SimpleStringProperty(this, "text", "");
    private final ObservableList<ActionElement> elements = new Elements();

    /**
     * Creates a group without text nor element yet, such as one an FXML file declares.
     */
    public ActionGroup() {
        // Given its text and elements afterwards
    }

    /**
     * Creates a group of the given elements.
     *
     * @param text     the text of the menu showing the group
     * @param elements the actions, the groups shown as submenus and the separators of the group
     * @return the group
     */
    public static ActionGroup of(String text, ActionElement... elements) {
        ActionGroup group = new ActionGroup();
        group.setText(requireNonNull(text, "text"));
        group.getElements().setAll(List.of(elements));
        return group;
    }

    /**
     * Gives the text of the menu showing the group.
     *
     * @return the property of the text
     */
    public StringProperty textProperty() {
        return text;
    }

    /**
     * Gives the text of the menu showing the group.
     *
     * @return the text
     */
    public String getText() {
        return requireNonNullElse(text.get(), "");
    }

    /**
     * Changes the text of the menu showing the group.
     *
     * @param text the text
     */
    public void setText(String text) {
        this.text.set(text);
    }

    /**
     * Gives the elements of the group, which the menus showing it follow.
     *
     * @return the modifiable list of the actions, the groups shown as submenus and the separators, refusing
     *         {@code null}
     */
    public ObservableList<ActionElement> getElements() {
        return elements;
    }

    @Override
    public String toString() {
        return "ActionGroup[" + getText() + "]";
    }

    /**
     * The elements of a group, refusing {@code null}.
     */
    private static final class Elements extends ModifiableObservableListBase<ActionElement> {

        private final List<ActionElement> list = new ArrayList<>();

        @Override
        public ActionElement get(int index) {
            return list.get(index);
        }

        @Override
        public int size() {
            return list.size();
        }

        @Override
        protected void doAdd(int index, ActionElement element) {
            list.add(index, requireNonNull(element, "element"));
        }

        @Override
        protected ActionElement doSet(int index, ActionElement element) {
            return list.set(index, requireNonNull(element, "element"));
        }

        @Override
        protected ActionElement doRemove(int index) {
            return list.remove(index);
        }
    }
}
