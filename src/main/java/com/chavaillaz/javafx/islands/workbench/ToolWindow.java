package com.chavaillaz.javafx.islands.workbench;

import static java.util.Objects.requireNonNull;
import static java.util.Objects.requireNonNullElse;
import static javafx.beans.binding.Bindings.createStringBinding;
import static javafx.collections.FXCollections.observableArrayList;

import java.util.List;
import java.util.function.Supplier;
import javafx.beans.NamedArg;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.input.KeyCombination;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.icon.Icon;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * A panel docked on a side of the {@link Workbench}, or under its content, in an island of its own, which a button of
 * a stripe shows and hides.
 * <p>
 * Its header shows its title, the buttons of its actions and a button hiding it. It keeps its width while the window
 * is resized, or its height when docked at the bottom, the content taking what is left, and the user resizes it by
 * dragging the gap beside it, or above it. The tool windows showing on the same side share it: stacked from top to
 * bottom on the left or the right, side by side at the bottom, each taking its {@link #weightProperty() share}, which
 * dragging the gap between two of them changes.
 * <p>
 * The user moves a tool window to another side by dragging its button to another stripe, or from the menu of its
 * button. The user changes nothing the application binds, such as the visibility of a tool window.
 * <p>
 * Its content can change, such as a view switching to the item selected, and can be created the first time the tool
 * window shows, so that a view slow to build costs nothing while hidden.
 * <p>
 * An FXML file declares a tool window as an element of the {@code toolWindows} of a workbench, its identifier, title,
 * icon and shortcut given as attributes, its content and actions as the elements {@code content} and
 * {@code actions}.
 */
public final class ToolWindow {

    /** The width of a tool window unless given another one, in pixels. */
    public static final double DEFAULT_WIDTH = 600;

    /** The narrowest a tool window gets while the window has the room, in pixels. */
    public static final double MIN_WIDTH = 160;

    /** The height of a tool window docked at the bottom unless given another one, in pixels. */
    public static final double DEFAULT_HEIGHT = 240;

    /** The lowest a tool window docked at the bottom gets while the window has the room, in pixels. */
    public static final double MIN_HEIGHT = 100;

    /** The share of its side a tool window takes unless given another one, beside the others showing there. */
    public static final double DEFAULT_WEIGHT = 1;

    private final String id;
    private final StringProperty title = new SimpleStringProperty(this, "title");
    private final Icon icon;
    private final ObjectProperty<ToolWindowAnchor> anchor =
            new SimpleObjectProperty<>(this, "anchor", ToolWindowAnchor.LEFT);
    private final ObjectProperty<@Nullable Node> content = new SimpleObjectProperty<>(this, "content");
    private @Nullable Supplier<? extends Node> contentFactory;
    private final ObservableList<Action> actions = observableArrayList();
    private final BooleanProperty visible = new SimpleBooleanProperty(this, "visible", true);
    private final DoubleProperty width = new SimpleDoubleProperty(this, "width", DEFAULT_WIDTH);
    private final DoubleProperty height = new SimpleDoubleProperty(this, "height", DEFAULT_HEIGHT);
    private final DoubleProperty weight = new SimpleDoubleProperty(this, "weight", DEFAULT_WEIGHT);
    private final Action toggleAction;
    private final Action hideAction;
    private @Nullable Workbench workbench;

    /**
     * Creates a tool window docking on the left, such as one an FXML file declares, given its content afterwards:
     * code describes one with a {@link #builder builder}.
     *
     * @param id          the identifier of the tool window, unique in the workbench, which its state is saved under
     * @param title       the title of the tool window, shown in its header and the tooltip of its button
     * @param icon        the icon of its button
     * @param accelerator the shortcut of the action showing and hiding the tool window, or {@code null} for none
     * @throws IllegalArgumentException when the identifier is blank
     */
    public ToolWindow(@NamedArg("id") String id, @NamedArg("title") String title, @NamedArg("icon") Icon icon,
                      @NamedArg("accelerator") @Nullable KeyCombination accelerator) {
        if (requireNonNull(id, "id").isBlank()) {
            throw new IllegalArgumentException("A tool window needs an identifier");
        }
        this.id = id;
        this.title.set(requireNonNull(title, "title"));
        this.icon = requireNonNull(icon, "icon");
        // A content given drops the one waiting to be created
        content.subscribe((previous, current) -> contentFactory = null);
        toggleAction = new Action(id + ".toggle", title, icon, accelerator, true);
        toggleAction.textProperty().bind(this.title);
        toggleAction.descriptionProperty().bind(createStringBinding(
                () -> Texts.format("toolWindow.toggle", getTitle()), this.title));
        toggleAction.selectedProperty().bind(visible);
        toggleAction.setOnAction(event -> toggle());
        hideAction = Action.builder(id + ".hide", Texts.get("toolWindow.hide"))
                .icon(Icons.HIDE)
                .handler(this::hide)
                .build();
    }

    private ToolWindow(Builder builder) {
        this(builder.id, builder.title, builder.icon, builder.accelerator);
        anchor.set(builder.anchor);
        content.set(builder.content);
        contentFactory = builder.contentFactory;
        actions.setAll(builder.actions);
        width.set(builder.width);
        height.set(builder.height);
    }

    /**
     * Starts describing a tool window.
     *
     * @param id      the identifier of the tool window, unique in the workbench, which its state is saved under
     * @param title   the title of the tool window, shown in its header and the tooltip of its button
     * @param icon    the icon of its button
     * @param content what the tool window shows under its header
     * @return the builder of the tool window
     * @throws IllegalArgumentException when the identifier is blank
     */
    public static Builder builder(String id, String title, Icon icon, Node content) {
        return new Builder(id, title, icon, requireNonNull(content, "content"), null);
    }

    /**
     * Starts describing a tool window whose content is created the first time it shows in a workbench, such as a view
     * slow to build or seldom opened: the content is not created while the tool window stays hidden.
     *
     * @param id      the identifier of the tool window, unique in the workbench, which its state is saved under
     * @param title   the title of the tool window, shown in its header and the tooltip of its button
     * @param icon    the icon of its button
     * @param content creates what the tool window shows under its header, called once on the JavaFX application thread
     * @return the builder of the tool window
     * @throws IllegalArgumentException when the identifier is blank
     */
    public static Builder builder(String id, String title, Icon icon, Supplier<? extends Node> content) {
        return new Builder(id, title, icon, null, requireNonNull(content, "content"));
    }

    /**
     * Gives the identifier of the tool window.
     *
     * @return the identifier, unique in the workbench
     */
    public String getId() {
        return id;
    }

    /**
     * Gives the title of the tool window.
     *
     * @return the title
     */
    public String getTitle() {
        return requireNonNullElse(title.get(), "");
    }

    /**
     * Gives the title of the tool window, which its header, its button and the menu items showing it follow.
     *
     * @return the property of the title
     */
    public StringProperty titleProperty() {
        return title;
    }

    /**
     * Renames the tool window.
     *
     * @param title the title, such as one telling how many items the tool window lists
     */
    public void setTitle(String title) {
        this.title.set(title);
    }

    /**
     * Gives the icon of the button of the tool window.
     *
     * @return the icon
     */
    public Icon getIcon() {
        return icon;
    }

    /**
     * Gives the side of the workbench the tool window docks on, which the user changes by moving it.
     *
     * @return the property of the side, {@link ToolWindowAnchor#LEFT} unless told otherwise, or while {@code null}
     */
    public ObjectProperty<ToolWindowAnchor> anchorProperty() {
        return anchor;
    }

    /**
     * Gives the side of the workbench the tool window docks on.
     *
     * @return the side
     */
    public ToolWindowAnchor getAnchor() {
        return requireNonNullElse(anchor.get(), ToolWindowAnchor.LEFT);
    }

    /**
     * Moves the tool window to another side of the workbench.
     *
     * @param anchor the side
     */
    public void setAnchor(ToolWindowAnchor anchor) {
        this.anchor.set(anchor);
    }

    /**
     * Gives what the tool window shows under its header, which its island follows as it changes.
     *
     * @return the property of the content, holding {@code null} until a content created on first show is created
     */
    public ObjectProperty<@Nullable Node> contentProperty() {
        return content;
    }

    /**
     * Gives what the tool window shows under its header.
     *
     * @return the content, or {@code null} for none yet
     */
    public @Nullable Node getContent() {
        return content.get();
    }

    /**
     * Shows another content under the header of the tool window, such as a view of the item selected. A content
     * waiting to be created on first show is created no more.
     *
     * @param content the content, or {@code null} for none
     */
    public void setContent(@Nullable Node content) {
        this.content.set(content);
    }

    /**
     * Gives the actions whose buttons the header shows, before the one hiding the tool window, which the application
     * changes as what the tool window shows changes: the header and the shortcuts follow them.
     *
     * @return the modifiable list of the actions, in the order of their buttons
     */
    public ObservableList<Action> getActions() {
        return actions;
    }

    /**
     * Gives the action showing the tool window when hidden and hiding it when shown, which its stripe button and
     * menu item perform. Docked, the tool window takes the focus once shown this way, and gives it back to the content
     * of the window once hidden while holding it.
     *
     * @return the toggle action, selected while the tool window shows
     */
    public Action getToggleAction() {
        return toggleAction;
    }

    /**
     * Gives the action hiding the tool window, which the last button of its header performs, the focus going back to
     * the content of the window when the tool window held it.
     *
     * @return the action
     */
    public Action getHideAction() {
        return hideAction;
    }

    /**
     * Gives whether the tool window shows.
     *
     * @return the property of the visibility
     */
    public BooleanProperty visibleProperty() {
        return visible;
    }

    /**
     * Tells whether the tool window shows.
     *
     * @return {@code true} when it shows
     */
    public boolean isVisible() {
        return visible.get();
    }

    /**
     * Shows or hides the tool window, leaving the focus where it stands, such as when the application restores the tool
     * windows the user left showing: the toggle action, which the user performs, moves the focus as well.
     *
     * @param visible {@code true} to show it
     */
    public void setVisible(boolean visible) {
        this.visible.set(visible);
    }

    /**
     * Gives the width the tool window takes while the window has the room, in pixels.
     *
     * @return the property of the width, which dragging the gap beside the tool window changes
     */
    public DoubleProperty widthProperty() {
        return width;
    }

    /**
     * Gives the width the tool window takes while the window has the room.
     *
     * @return the width in pixels
     */
    public double getWidth() {
        return width.get();
    }

    /**
     * Changes the width the tool window takes while the window has the room.
     *
     * @param width the width in pixels
     */
    public void setWidth(double width) {
        this.width.set(width);
    }

    /**
     * Gives the height the tool window takes when docked at the bottom, while the window has the room, in pixels.
     *
     * @return the property of the height, which dragging the gap above the tool window changes
     */
    public DoubleProperty heightProperty() {
        return height;
    }

    /**
     * Gives the height the tool window takes when docked at the bottom, while the window has the room.
     *
     * @return the height in pixels
     */
    public double getHeight() {
        return height.get();
    }

    /**
     * Changes the height the tool window takes when docked at the bottom, while the window has the room.
     *
     * @param height the height in pixels
     */
    public void setHeight(double height) {
        this.height.set(height);
    }

    /**
     * Gives the share of its side the tool window takes beside the others showing there: its height on the left or
     * the right, its width at the bottom.
     *
     * @return the property of the share, {@link #DEFAULT_WEIGHT} unless told otherwise, which dragging the gap between
     *         two tool windows changes
     */
    public DoubleProperty weightProperty() {
        return weight;
    }

    /**
     * Gives the share of its side the tool window takes beside the others showing there.
     *
     * @return the share, relative to those of the others
     */
    public double getWeight() {
        return weight.get();
    }

    /**
     * Changes the share of its side the tool window takes beside the others showing there.
     *
     * @param weight the share, relative to those of the others
     */
    public void setWeight(double weight) {
        this.weight.set(weight);
    }

    /**
     * Creates the content waiting to be created on first show, once the tool window shows in a workbench, unless the
     * application binds the content.
     */
    void createContent() {
        Supplier<? extends Node> factory = contentFactory;
        if (factory != null && content.get() == null && !content.isBound()) {
            contentFactory = null;
            content.set(requireNonNull(factory.get(), () -> "The tool window " + id + " was given no content"));
        }
    }

    /**
     * Gives the workbench the tool window docks in, which moves the focus when the user shows or hides it.
     *
     * @return the workbench, or {@code null} while undocked
     */
    @Nullable Workbench getWorkbench() {
        return workbench;
    }

    /**
     * Tells the tool window the workbench it docks in.
     *
     * @param workbench the workbench, or {@code null} once undocked
     */
    void setWorkbench(@Nullable Workbench workbench) {
        this.workbench = workbench;
    }

    private void toggle() {
        if (visible.isBound()) {
            return;
        }
        if (workbench == null) {
            setVisible(!isVisible());
        } else {
            workbench.toggle(this);
        }
    }

    private void hide() {
        if (visible.isBound()) {
            return;
        }
        if (workbench == null) {
            setVisible(false);
        } else {
            workbench.hide(this);
        }
    }

    /**
     * Describes a tool window, step by step, before {@link #build() building} it.
     */
    public static final class Builder {

        private final String id;
        private final String title;
        private final Icon icon;
        private final @Nullable Node content;
        private final @Nullable Supplier<? extends Node> contentFactory;
        private ToolWindowAnchor anchor = ToolWindowAnchor.LEFT;
        private double width = DEFAULT_WIDTH;
        private double height = DEFAULT_HEIGHT;
        private @Nullable KeyCombination accelerator;
        private List<Action> actions = List.of();

        private Builder(String id, String title, Icon icon, @Nullable Node content,
                        @Nullable Supplier<? extends Node> contentFactory) {
            if (requireNonNull(id, "id").isBlank()) {
                throw new IllegalArgumentException("A tool window needs an identifier");
            }
            this.id = id;
            this.title = requireNonNull(title, "title");
            this.icon = requireNonNull(icon, "icon");
            this.content = content;
            this.contentFactory = contentFactory;
        }

        /**
         * Docks the tool window on a side first, the left one unless told otherwise.
         *
         * @param anchor the side
         * @return this builder
         */
        public Builder anchor(ToolWindowAnchor anchor) {
            this.anchor = requireNonNull(anchor, "anchor");
            return this;
        }

        /**
         * Gives the tool window its width, {@link #DEFAULT_WIDTH} unless told otherwise.
         *
         * @param width the width in pixels
         * @return this builder
         * @throws IllegalArgumentException when the width is not a positive number
         */
        public Builder width(double width) {
            this.width = size(width);
            return this;
        }

        /**
         * Gives the tool window its height when docked at the bottom, {@link #DEFAULT_HEIGHT} unless told otherwise.
         *
         * @param height the height in pixels
         * @return this builder
         * @throws IllegalArgumentException when the height is not a positive number
         */
        public Builder height(double height) {
            this.height = size(height);
            return this;
        }

        /**
         * Gives a shortcut to the action showing and hiding the tool window.
         *
         * @param accelerator the combination of keys, such as {@code Shortcut+1}
         * @return this builder
         */
        public Builder accelerator(KeyCombination accelerator) {
            this.accelerator = requireNonNull(accelerator, "accelerator");
            return this;
        }

        /**
         * Gives the actions whose buttons the header of the tool window shows.
         *
         * @param actions the actions, in the order of their buttons
         * @return this builder
         */
        public Builder actions(Action... actions) {
            this.actions = List.of(actions);
            return this;
        }

        /**
         * Builds the tool window described, showing.
         *
         * @return the tool window
         */
        public ToolWindow build() {
            return new ToolWindow(this);
        }

        private static double size(double pixels) {
            if (!Double.isFinite(pixels) || pixels <= 0) {
                throw new IllegalArgumentException("A tool window cannot be " + pixels + " pixels large");
            }
            return pixels;
        }
    }
}
