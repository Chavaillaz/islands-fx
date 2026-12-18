package com.chavaillaz.javafx.islands.action;

import static javafx.beans.binding.Bindings.createObjectBinding;
import static javafx.beans.binding.Bindings.createStringBinding;

import java.util.List;
import java.util.stream.Stream;
import javafx.beans.Observable;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Side;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import org.jspecify.annotations.Nullable;

import com.chavaillaz.javafx.islands.icon.Icon;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

/**
 * Shows actions as toolbar buttons: borderless and showing the icon of the action, their background marking when
 * hovered or pressed, their tooltip giving the text and shortcut of the action.
 * <p>
 * The buttons carry the style class {@code action-button}. They do not take the keyboard focus, which stays where the
 * user works, the shortcuts of the actions standing for them. A button an FXML file declares shows an action through
 * the static property {@code ActionButtons.action}, such as {@code <Button ActionButtons.action="$refresh"/>}.
 */
public final class ActionButtons {

    private ActionButtons() {
    }

    /**
     * Creates a button performing an action, showing its icon at the size of the grid of icons.
     *
     * @param action the action
     * @return a toggle button reflecting whether a toggle action is selected, a button otherwise
     */
    public static ButtonBase create(Action action) {
        return create(action, IconView.GRID);
    }

    /**
     * Creates a button performing an action.
     *
     * @param action   the action
     * @param iconSize the size of the icon in pixels
     * @return a toggle button reflecting whether a toggle action is selected, a button otherwise
     */
    public static ButtonBase create(Action action, double iconSize) {
        ButtonBase button = action.isToggle() ? new ToggleButton() : new Button();
        show(button, action, iconSize);
        return button;
    }

    /**
     * Makes a button the application created show an action, as a button {@link #create(Action) created} for it does,
     * such as a button an FXML file declares.
     *
     * @param button the button, a toggle button for a toggle action and a button otherwise
     * @param action the action
     * @throws IllegalArgumentException when the button and the action do not match
     */
    public static void setAction(ButtonBase button, Action action) {
        if (action.isToggle() != button instanceof ToggleButton) {
            throw new IllegalArgumentException("The action " + action.getId()
                    + (action.isToggle() ? " toggles a state, shown by a toggle button" : " shows in a button"));
        }
        show(button, action, IconView.GRID);
    }

    /**
     * Gives the action a button shows.
     *
     * @param button the button
     * @return the action, or {@code null} for a button showing none
     */
    public static @Nullable Action getAction(ButtonBase button) {
        return button.getProperties().get(Action.class) instanceof Action action ? action : null;
    }

    private static void show(ButtonBase button, Action action, double iconSize) {
        button.getProperties().put(Action.class, action);
        if (button instanceof ToggleButton toggleButton) {
            action.followSelected(toggleButton.getProperties(), toggleButton::setSelected);
            // The button toggles itself when fired: it is set back to what the action toggled once performed
            toggleButton.setOnAction(event -> {
                action.perform();
                toggleButton.setSelected(action.isSelected());
            });
        } else {
            button.setOnAction(event -> action.perform());
        }
        configure(button, action.getIcon(), iconSize);
        follow(button, action);
        button.disableProperty().bind(action.disabledProperty());
    }

    /**
     * Makes a button follow the text of its action: its own text when it shows no icon, its tooltip, which gives the
     * shortcut of the action as well, and the text standing for it in the screen readers.
     */
    private static void follow(ButtonBase button, Action action) {
        button.textProperty().unbind();
        if (action.getIcon() == null) {
            button.textProperty().bind(action.textProperty());
        } else {
            button.setText("");
        }
        button.accessibleTextProperty().bind(action.textProperty());
        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(createStringBinding(action::tooltip,
                action.textProperty(), action.descriptionProperty(), action.acceleratorProperty()));
        button.setTooltip(tooltip);
    }

    /**
     * Creates a button opening the menu of a group below it, such as the settings of the main toolbar: the menu
     * follows the elements of the group, and the tooltip of the button its text.
     *
     * @param group    the group, whose elements the menu shows
     * @param icon     the icon of the button
     * @param iconSize the size of the icon in pixels
     * @return the button
     */
    public static Button createMenuButton(ActionGroup group, Icon icon, double iconSize) {
        Button button = createMenuButton(group.getText(), icon, ActionMenus.createContextMenu(group), iconSize);
        button.getTooltip().textProperty().bind(group.textProperty());
        button.accessibleTextProperty().bind(group.textProperty());
        return button;
    }

    /**
     * Creates a button opening a menu below it, such as the main menu of the main toolbar.
     *
     * @param text     the text of the button, which its tooltip shows
     * @param icon     the icon of the button
     * @param menu     the menu, which the button opens
     * @param iconSize the size of the icon in pixels
     * @return the button
     */
    public static Button createMenuButton(String text, Icon icon, ContextMenu menu, double iconSize) {
        Button button = new Button();
        configure(button, icon, iconSize);
        button.setTooltip(new Tooltip(text));
        button.setAccessibleText(text);
        button.setOnAction(event -> toggle(menu, button, 0));
        return button;
    }

    /**
     * Creates a toolbar button performing an action, joined to an arrow opening the menu of a group below them, such as
     * the other ways to run an application. The arrow opens the menu even while the action is disabled, and its
     * tooltip gives the text of the group.
     *
     * @param action the action the button performs
     * @param group  the group, whose elements the menu shows
     * @return the button of the action then the arrow, in a row carrying the style class {@code split-button}, the
     *         arrow carrying the style classes {@code action-button} and {@code split-arrow}
     */
    public static HBox createSplit(Action action, ActionGroup group) {
        ContextMenu menu = ActionMenus.createContextMenu(group);
        ButtonBase button = create(action);
        Button arrow = new Button();
        configure(arrow, Icons.CHEVRON_DOWN, IconView.GRID);
        arrow.getStyleClass().add("split-arrow");
        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(group.textProperty());
        arrow.setTooltip(tooltip);
        arrow.accessibleTextProperty().bind(group.textProperty());
        // The menu belongs to the arrow, so that a click on the button hides it, and lines up with the button
        arrow.setOnAction(event -> toggle(menu, arrow, button.getLayoutX() - arrow.getLayoutX()));
        HBox split = new HBox(button, arrow);
        split.getStyleClass().add("split-button");
        // A toolbar centers the row at the height of its buttons rather than stretching it
        split.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return split;
    }

    /**
     * Creates a toolbar button opening the menu of a group below it, such as the configurations an application runs:
     * it shows the text of the toggle action of the group selected, or else the text of the group, before a chevron.
     * The button and its menu follow the group as it changes.
     *
     * @param group the group, whose elements the menu shows
     * @return the button, carrying the style classes {@code action-button} and {@code dropdown-button}
     */
    public static Button createDropdown(ActionGroup group) {
        ContextMenu menu = ActionMenus.createContextMenu(group);
        ObservableValue<List<Action>> toggles = createObjectBinding(() -> group.getElements().stream()
                .filter(Action.class::isInstance)
                .map(Action.class::cast)
                .filter(Action::isToggle)
                .toList(), group.getElements());
        Button button = new Button();
        button.getStyleClass().setAll("action-button", "dropdown-button");
        // The text follows the toggle actions the group holds, and their state, as they change
        button.textProperty().bind(toggles.flatMap(actions -> createStringBinding(() -> actions.stream()
                .filter(Action::isSelected)
                .findFirst()
                .map(Action::getText)
                .orElse(group.getText()), dependencies(group, actions))));
        button.setGraphic(new IconView(Icons.CHEVRON_DOWN));
        button.setContentDisplay(ContentDisplay.RIGHT);
        Tooltip tooltip = new Tooltip();
        tooltip.textProperty().bind(group.textProperty());
        button.setTooltip(tooltip);
        button.accessibleTextProperty().bind(group.textProperty());
        button.setMnemonicParsing(false);
        button.setFocusTraversable(false);
        button.setOnAction(event -> toggle(menu, button, 0));
        return button;
    }

    /**
     * Makes a button the application created, such as one an FXML file declares, look as the buttons of actions:
     * borderless, showing an icon, leaving the focus where the user works. Its text, if any, moves to its tooltip,
     * unless it has one, and stands for it in the screen readers.
     *
     * @param button the button
     * @param icon   the icon it shows
     */
    public static void decorate(ButtonBase button, Icon icon) {
        String text = button.getText();
        if (text != null && !text.isEmpty()) {
            if (button.getTooltip() == null) {
                button.setTooltip(new Tooltip(text));
            }
            if (button.getAccessibleText() == null) {
                button.setAccessibleText(text);
            }
            button.setText(null);
        }
        button.getStyleClass().setAll("action-button");
        button.setGraphic(new IconView(icon));
        button.setMnemonicParsing(false);
        button.setFocusTraversable(false);
    }

    /**
     * Gives what the text of a dropdown depends on: the text of its group, and the state and text of its toggle
     * actions.
     */
    private static Observable[] dependencies(ActionGroup group, List<Action> toggles) {
        return Stream.concat(Stream.of(group.textProperty()), toggles.stream()
                        .flatMap(toggle -> Stream.of(toggle.selectedProperty(), toggle.textProperty())))
                .toArray(Observable[]::new);
    }

    /**
     * Opens a menu below its button, its left edge shifted by a distance, or hides it when it shows: a click on the
     * button owning a menu leaves it showing.
     */
    private static void toggle(ContextMenu menu, ButtonBase button, double shift) {
        if (menu.isShowing()) {
            menu.hide();
        } else {
            menu.show(button, Side.BOTTOM, shift, 4);
        }
    }

    private static void configure(ButtonBase button, @Nullable Icon icon, double iconSize) {
        button.getStyleClass().setAll("action-button");
        button.setGraphic(icon == null ? null : new IconView(icon, iconSize));
        button.setMnemonicParsing(false);
        button.setFocusTraversable(false);
    }
}
