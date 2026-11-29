package com.chavaillaz.fx.islands.action;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import java.util.Map;
import java.util.function.Consumer;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableStringValue;
import javafx.beans.value.WeakChangeListener;
import javafx.scene.input.KeyCombination;
import org.jspecify.annotations.Nullable;

import com.chavaillaz.fx.islands.icon.Icon;

/**
 * Something the user can do, described once and shown the same way wherever it stands: as a menu item, a toolbar
 * button or a tool window button (see {@link ActionMenus} and {@link ActionButtons}), each showing its text, icon and
 * shortcut, and following whether it is enabled.
 * <p>
 * An action does not hold the state it shows: it follows the observable values it is given, which its handler
 * changes. A toggle action, given whether it is {@link Builder#selected(ObservableBooleanValue) selected}, is shown as
 * a check menu item or a toggle button reflecting that value: choosing it runs the handler, which changes the value.
 * Its text can follow a value as well ({@link Builder#text(ObservableStringValue)}), such as the title of a tool window
 * the application renames, and so do the menu items, buttons and links showing it. Its shortcut can change once built,
 * such as when the user binds it to other keys, the menu items and tooltips showing it following.
 */
public final class Action implements ActionElement {

    /** The key keeping, in the properties of what shows a toggle action, the listener following its state. */
    private static final String SELECTION_KEY = Action.class.getName() + ".selection";

    private final String id;
    private final ReadOnlyStringWrapper text = new ReadOnlyStringWrapper(this, "text");
    private final ReadOnlyStringWrapper description = new ReadOnlyStringWrapper(this, "description");
    private final @Nullable Icon icon;
    private final @Nullable KeyCombination defaultAccelerator;
    private final ObjectProperty<@Nullable KeyCombination> accelerator =
            new SimpleObjectProperty<>(this, "accelerator");
    private final boolean toggle;
    private final ReadOnlyBooleanWrapper selected = new ReadOnlyBooleanWrapper(this, "selected");
    private final ReadOnlyBooleanWrapper disabled = new ReadOnlyBooleanWrapper(this, "disabled");
    private final Runnable handler;

    private Action(Builder builder) {
        id = builder.id;
        text.set(builder.text);
        if (builder.followedText != null) {
            text.bind(builder.followedText);
        }
        description.set(builder.description);
        if (builder.followedDescription != null) {
            description.bind(builder.followedDescription);
        }
        icon = builder.icon;
        defaultAccelerator = builder.accelerator;
        accelerator.set(builder.accelerator);
        toggle = builder.selected != null;
        handler = requireNonNull(builder.handler, () -> "The action " + id + " has no handler");
        if (builder.selected != null) {
            selected.bind(builder.selected);
        }
        if (builder.disabled != null) {
            disabled.bind(builder.disabled);
        }
    }

    /**
     * Starts describing an action.
     *
     * @param id   the identifier of the action, unique in the application, such as {@code records.refresh}
     * @param text the text of the action, as menus show it
     * @return the builder of the action
     * @throws IllegalArgumentException when the identifier is blank
     */
    public static Builder builder(String id, String text) {
        return new Builder(id, text);
    }

    /**
     * Gives the identifier of the action.
     *
     * @return the identifier, unique in the application
     */
    public String getId() {
        return id;
    }

    /**
     * Gives the text of the action, as menus show it.
     *
     * @return the text
     */
    public String getText() {
        return requireNonNullElse(text.get(), "");
    }

    /**
     * Gives the text of the action, which changes when it follows a value.
     *
     * @return the property following the text the action was given
     */
    public ReadOnlyStringProperty textProperty() {
        return text.getReadOnlyProperty();
    }

    /**
     * Gives what the action does, in a sentence its tooltip adds to its text.
     *
     * @return the description, or {@code null} for an action its text describes well enough
     */
    public @Nullable String getDescription() {
        String value = description.get();
        return value == null || value.isEmpty() ? null : value;
    }

    /**
     * Gives what the action does, which changes when it follows a value.
     *
     * @return the property following the description the action was given, empty or {@code null} for none
     */
    public ReadOnlyStringProperty descriptionProperty() {
        return description.getReadOnlyProperty();
    }

    /**
     * Gives the icon of the action, which toolbar buttons show instead of its text.
     *
     * @return the icon, or {@code null} for none
     */
    public @Nullable Icon getIcon() {
        return icon;
    }

    /**
     * Gives the shortcut performing the action, which its menu items and tooltips show.
     *
     * @return the combination of keys, or {@code null} for none
     */
    public @Nullable KeyCombination getAccelerator() {
        return accelerator.get();
    }

    /**
     * Gives the shortcut performing the action, which the user can change, such as to keys of their liking.
     *
     * @return the property of the shortcut, holding {@code null} for none
     */
    public ObjectProperty<@Nullable KeyCombination> acceleratorProperty() {
        return accelerator;
    }

    /**
     * Changes the shortcut performing the action, the menu items and tooltips showing it following.
     *
     * @param accelerator the combination of keys, or {@code null} for none
     */
    public void setAccelerator(@Nullable KeyCombination accelerator) {
        this.accelerator.set(accelerator);
    }

    /**
     * Gives the shortcut the action was built with, which the one it has differs from once the user changed it.
     *
     * @return the combination of keys, or {@code null} for none
     */
    public @Nullable KeyCombination getDefaultAccelerator() {
        return defaultAccelerator;
    }

    /**
     * Tells whether the action toggles a state, being then shown as selected or not.
     *
     * @return {@code true} for a toggle action
     */
    public boolean isToggle() {
        return toggle;
    }

    /**
     * Gives whether the state a toggle action toggles is on, which is always {@code false} for another action.
     *
     * @return the property following the value the action was given
     */
    public ReadOnlyBooleanProperty selectedProperty() {
        return selected.getReadOnlyProperty();
    }

    /**
     * Tells whether the state a toggle action toggles is on.
     *
     * @return {@code true} when on, always {@code false} for an action toggling nothing
     */
    public boolean isSelected() {
        return selected.get();
    }

    /**
     * Gives whether the action cannot be performed at the moment, which disables what shows it.
     *
     * @return the property following the value the action was given
     */
    public ReadOnlyBooleanProperty disabledProperty() {
        return disabled.getReadOnlyProperty();
    }

    /**
     * Tells whether the action cannot be performed at the moment.
     *
     * @return {@code true} when disabled
     */
    public boolean isDisabled() {
        return disabled.get();
    }

    /**
     * Performs the action, unless it is disabled.
     */
    public void perform() {
        if (!isDisabled()) {
            handler.run();
        }
    }

    /**
     * Gives the text of a tooltip presenting the action: its text and shortcut, then its description.
     *
     * @return the text of the tooltip
     */
    public String tooltip() {
        StringBuilder tooltip = new StringBuilder(getText());
        KeyCombination shortcut = getAccelerator();
        if (shortcut != null) {
            tooltip.append("  ").append(shortcut.getDisplayText());
        }
        String about = getDescription();
        if (about != null) {
            tooltip.append('\n').append(about);
        }
        return tooltip.toString();
    }

    @Override
    public String toString() {
        return "Action[" + id + "]";
    }

    /**
     * Selects what shows the action as the action is selected, now and at each change, through a listener kept in the
     * properties of what shows it: the action, which outlives its menu items and buttons, holds none of them.
     *
     * @param properties the properties of the menu item or button showing the action
     * @param select     selects it or not
     */
    void followSelected(Map<Object, Object> properties, Consumer<Boolean> select) {
        ChangeListener<Boolean> listener = (observable, previous, current) -> select.accept(current);
        properties.put(SELECTION_KEY, listener);
        selected.addListener(new WeakChangeListener<>(listener));
        select.accept(isSelected());
    }

    /**
     * Describes an action, step by step, before {@link #build() building} it.
     */
    public static final class Builder {

        private final String id;
        private final String text;
        private @Nullable ObservableStringValue followedText;
        private @Nullable String description;
        private @Nullable ObservableStringValue followedDescription;
        private @Nullable Icon icon;
        private @Nullable KeyCombination accelerator;
        private @Nullable ObservableBooleanValue selected;
        private @Nullable ObservableBooleanValue disabled;
        private @Nullable Runnable handler;

        private Builder(String id, String text) {
            if (requireNonNull(id, "id").isBlank()) {
                throw new IllegalArgumentException("An action needs an identifier");
            }
            this.id = id;
            this.text = requireNonNull(text, "text");
        }

        /**
         * Makes the text of the action follow a value instead of the one given first, such as the title of a tool
         * window the application renames: the menu items, buttons and links showing the action follow it as well.
         *
         * @param text the text of the action, as menus show it
         * @return this builder
         */
        public Builder text(ObservableStringValue text) {
            this.followedText = requireNonNull(text, "text");
            return this;
        }

        /**
         * Gives the action a description, which its tooltip adds to its text.
         *
         * @param description what the action does, in a sentence
         * @return this builder
         */
        public Builder description(String description) {
            this.description = requireNonNull(description, "description");
            return this;
        }

        /**
         * Gives the action a description following a value, such as one naming the title of a tool window renamed.
         *
         * @param description what the action does, in a sentence
         * @return this builder
         */
        public Builder description(ObservableStringValue description) {
            this.followedDescription = requireNonNull(description, "description");
            return this;
        }

        /**
         * Gives the action an icon, which toolbar buttons show instead of its text.
         *
         * @param icon the icon
         * @return this builder
         */
        public Builder icon(Icon icon) {
            this.icon = requireNonNull(icon, "icon");
            return this;
        }

        /**
         * Gives the action a shortcut, which performs it from anywhere in the window once a workbench knows the
         * action, and which its menu items show: the default one, which the action keeps until told another one.
         *
         * @param accelerator the combination of keys, such as {@code Shortcut+R}
         * @return this builder
         */
        public Builder accelerator(KeyCombination accelerator) {
            this.accelerator = requireNonNull(accelerator, "accelerator");
            return this;
        }

        /**
         * Makes the action a toggle action, shown as selected while the given value is {@code true}.
         *
         * @param selected whether the state the action toggles is on, which the handler changes
         * @return this builder
         */
        public Builder selected(ObservableBooleanValue selected) {
            this.selected = requireNonNull(selected, "selected");
            return this;
        }

        /**
         * Disables the action while the given value is {@code true}.
         *
         * @param disabled whether the action cannot be performed
         * @return this builder
         */
        public Builder disabled(ObservableBooleanValue disabled) {
            this.disabled = requireNonNull(disabled, "disabled");
            return this;
        }

        /**
         * Gives the action what it does, which every action needs.
         *
         * @param handler what the action does, run on the JavaFX application thread
         * @return this builder
         */
        public Builder handler(Runnable handler) {
            this.handler = requireNonNull(handler, "handler");
            return this;
        }

        /**
         * Builds the action described.
         *
         * @return the action
         * @throws NullPointerException when no handler was given
         */
        public Action build() {
            return new Action(this);
        }
    }
}
