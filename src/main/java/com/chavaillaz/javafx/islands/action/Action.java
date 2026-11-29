package com.chavaillaz.javafx.islands.action;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;

import java.util.Map;
import java.util.function.Consumer;
import javafx.beans.NamedArg;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.Property;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableStringValue;
import javafx.beans.value.ObservableValue;
import javafx.beans.value.WeakChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.input.KeyCombination;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.icon.Icon;

/**
 * Something the user can do, described once and shown the same way wherever it stands: as a menu item, a toolbar
 * button or a tool window button (see {@link ActionMenus} and {@link ActionButtons}), each showing its text, icon and
 * shortcut, and following whether it is enabled.
 * <p>
 * Its text, description, shortcut and state are properties, which the menu items, buttons and links showing it follow.
 * The builder binds them to the observable values it is given, which the handler of the action changes. A toggle
 * action, given whether it is {@link Builder#selected(ObservableBooleanValue) selected}, is shown as a check menu item
 * or a toggle button reflecting that value: choosing it runs the handler, which changes the value. Its text can follow
 * the title of a tool window the application renames ({@link Builder#text(ObservableStringValue)}), and its shortcut
 * can change once built, such as when the user binds it to other keys.
 * <p>
 * An FXML file declares an action as an element, its identifier, text, icon, shortcut and whether it toggles a state
 * given as attributes, and its handler as {@code onAction}. Being made through its constructor, its properties take no
 * binding there: the controller binds them.
 */
public final class Action implements ActionElement {

    /** The key keeping, in the properties of what shows a toggle action, the listener following its state. */
    private static final String SELECTION_KEY = Action.class.getName() + ".selection";

    private final String id;
    private final StringProperty text = new SimpleStringProperty(this, "text", "");
    private final StringProperty description = new SimpleStringProperty(this, "description");
    private final @Nullable Icon icon;
    private final @Nullable KeyCombination defaultAccelerator;
    private final ObjectProperty<@Nullable KeyCombination> accelerator =
            new SimpleObjectProperty<>(this, "accelerator");
    private final boolean toggle;
    private final BooleanProperty selected = new SimpleBooleanProperty(this, "selected");
    private final BooleanProperty disabled = new SimpleBooleanProperty(this, "disabled");
    private final ObjectProperty<@Nullable EventHandler<ActionEvent>> onAction =
            new SimpleObjectProperty<>(this, "onAction");

    /**
     * Creates an action, such as one an FXML file declares: code describes one with a {@link #builder builder}.
     *
     * @param id          the identifier of the action, unique in the application, such as {@code records.refresh}
     * @param text        the text of the action, as menus show it
     * @param icon        the icon of the action, or {@code null} for none
     * @param accelerator the shortcut of the action, kept as its default, or {@code null} for none
     * @param toggle      whether the action toggles a state, which its {@link #selectedProperty() selection} gives
     * @throws IllegalArgumentException when the identifier is blank
     */
    public Action(@NamedArg("id") String id, @NamedArg("text") String text, @NamedArg("icon") @Nullable Icon icon,
                  @NamedArg("accelerator") @Nullable KeyCombination accelerator,
                  @NamedArg("toggle") boolean toggle) {
        this.id = checkedId(id);
        this.text.set(requireNonNull(text, "text"));
        this.icon = icon;
        this.defaultAccelerator = accelerator;
        this.accelerator.set(accelerator);
        this.toggle = toggle;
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
     * Gives the text of the action, which its menu items, buttons and links follow.
     *
     * @return the property of the text
     */
    public StringProperty textProperty() {
        return text;
    }

    /**
     * Changes the text of the action.
     *
     * @param text the text, as menus show it
     */
    public void setText(String text) {
        this.text.set(text);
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
     * Gives what the action does, which its tooltips follow.
     *
     * @return the property of the description, empty or {@code null} for none
     */
    public StringProperty descriptionProperty() {
        return description;
    }

    /**
     * Changes what the action does.
     *
     * @param description what the action does, in a sentence, or {@code null} for none
     */
    public void setDescription(@Nullable String description) {
        this.description.set(description);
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
     * Gives whether the state a toggle action toggles is on, which the check menu items and toggle buttons showing it
     * follow, and which an action toggling nothing leaves unused.
     *
     * @return the property of the state, bound by the builder to the value it was given
     */
    public BooleanProperty selectedProperty() {
        return selected;
    }

    /**
     * Tells whether the state a toggle action toggles is on.
     *
     * @return {@code true} when on, {@code false} unless told otherwise for an action toggling nothing
     */
    public boolean isSelected() {
        return selected.get();
    }

    /**
     * Tells whether the state a toggle action toggles is on, such as from its handler when nothing else holds it.
     *
     * @param selected {@code true} when on
     */
    public void setSelected(boolean selected) {
        this.selected.set(selected);
    }

    /**
     * Gives whether the action cannot be performed at the moment, which disables what shows it.
     *
     * @return the property of the state, bound by the builder to the value it was given
     */
    public BooleanProperty disabledProperty() {
        return disabled;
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
     * Disables the action, or enables it.
     *
     * @param disabled {@code true} when the action cannot be performed
     */
    public void setDisabled(boolean disabled) {
        this.disabled.set(disabled);
    }

    /**
     * Gives what the action does when performed, which the builder sets to its handler, and an FXML file to a method
     * of its controller ({@code onAction="#refresh"}).
     *
     * @return the property of the handler, holding {@code null} for an action doing nothing yet
     */
    public ObjectProperty<@Nullable EventHandler<ActionEvent>> onActionProperty() {
        return onAction;
    }

    /**
     * Gives what the action does when performed.
     *
     * @return the handler, or {@code null} for none
     */
    public @Nullable EventHandler<ActionEvent> getOnAction() {
        return onAction.get();
    }

    /**
     * Changes what the action does when performed.
     *
     * @param handler the handler, run on the JavaFX application thread, or {@code null} for none
     */
    public void setOnAction(@Nullable EventHandler<ActionEvent> handler) {
        onAction.set(handler);
    }

    /**
     * Performs the action, unless it is disabled: its handler is given an event whose source is the action.
     */
    public void perform() {
        EventHandler<ActionEvent> handler = getOnAction();
        if (!isDisabled() && handler != null) {
            handler.handle(new ActionEvent(this, null));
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

    private static String checkedId(String id) {
        if (requireNonNull(id, "id").isBlank()) {
            throw new IllegalArgumentException("An action needs an identifier");
        }
        return id;
    }

    /**
     * Selects what shows the action as the action is selected, now and at each change, through a listener kept in the
     * properties of what shows it: the action, which outlives its menu items and buttons, holds none of them. What
     * showed another action before stops following it.
     *
     * @param properties the properties of the menu item or button showing the action
     * @param select     selects it or not
     */
    void followSelected(Map<Object, Object> properties, Consumer<Boolean> select) {
        unfollowSelected(properties);
        ChangeListener<Boolean> listener = (observable, previous, current) -> select.accept(current);
        WeakChangeListener<Boolean> weakListener = new WeakChangeListener<>(listener);
        properties.put(SELECTION_KEY, new Selection(this, listener, weakListener));
        selected.addListener(weakListener);
        select.accept(isSelected());
    }

    /**
     * Stops what showed an action following whether it is selected.
     *
     * @param properties the properties of the menu item or button that showed the action
     */
    static void unfollowSelected(Map<Object, Object> properties) {
        if (properties.remove(SELECTION_KEY) instanceof Selection former) {
            former.action().selected.removeListener(former.weakListener());
        }
    }

    /**
     * The action followed by what shows it, through the listener it holds and the weak one the action holds.
     */
    private record Selection(Action action, ChangeListener<Boolean> listener,
                             WeakChangeListener<Boolean> weakListener) {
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
            this.id = checkedId(id);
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
            Runnable run = requireNonNull(handler, () -> "The action " + id + " has no handler");
            Action action = new Action(id, text, icon, accelerator, selected != null);
            action.setDescription(description);
            bind(action.textProperty(), followedText);
            bind(action.descriptionProperty(), followedDescription);
            bind(action.selectedProperty(), selected);
            bind(action.disabledProperty(), disabled);
            action.setOnAction(event -> run.run());
            return action;
        }

        private static <T> void bind(Property<T> property, @Nullable ObservableValue<? extends T> value) {
            if (value != null) {
                property.bind(value);
            }
        }
    }
}
