package com.chavaillaz.javafx.islands.action;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ActionButtons")
class ActionButtonsTest {

    @Test
    @DisplayName("Shows an action as a borderless button of its icon, out of the keyboard focus")
    void showsActionAsButton() {
        SimpleBooleanProperty performed = new SimpleBooleanProperty();
        SimpleBooleanProperty disabled = new SimpleBooleanProperty();
        Action action = Action.builder("test.refresh", "Refresh")
                .icon(Icons.REFRESH)
                .disabled(disabled)
                .handler(() -> performed.set(true))
                .build();
        ButtonBase button = ActionButtons.create(action);

        assertThat(button).isInstanceOf(Button.class);
        assertThat(button.getStyleClass()).containsExactly("action-button");
        assertThat(button.getGraphic()).isInstanceOf(IconView.class);
        assertThat(button.getTooltip().getText()).isEqualTo("Refresh");
        assertThat(button.getAccessibleText()).isEqualTo("Refresh");
        assertThat(button.isFocusTraversable()).isFalse();

        button.fire();
        assertThat(performed.get()).isTrue();

        disabled.set(true);
        assertThat(button.isDisable()).isTrue();
    }

    @Test
    @DisplayName("Shows the text of an action without icon")
    void showsTextWithoutIcon() {
        ButtonBase button = ActionButtons.create(Action.builder("test.run", "Run").handler(() -> { }).build());

        assertThat(button.getText()).isEqualTo("Run");
        assertThat(button.getGraphic()).isNull();
    }

    @Test
    @DisplayName("Shows a toggle action as a toggle button reflecting its state")
    void showsToggleActionAsToggleButton() {
        SimpleBooleanProperty shown = new SimpleBooleanProperty(false);
        Action action = Action.builder("test.toggle", "Orders")
                .icon(Icons.RECORDS)
                .selected(shown)
                .handler(() -> shown.set(!shown.get()))
                .build();
        ButtonBase button = ActionButtons.create(action, 20);

        assertThat(button).isInstanceOfSatisfying(ToggleButton.class, toggleButton -> {
            assertThat(toggleButton.isSelected()).isFalse();
            toggleButton.fire();
            assertThat(shown.get()).isTrue();
            assertThat(toggleButton.isSelected()).isTrue();
            shown.set(false);
            assertThat(toggleButton.isSelected()).isFalse();
        });
        assertThat(((IconView) button.getGraphic()).getPrefWidth()).isEqualTo(20);
    }

    @Test
    @DisplayName("Opens a menu of actions below a menu button")
    void opensMenuBelowButton() {
        Action action = Action.builder("test.run", "Run").handler(() -> { }).build();
        ActionGroup settings = ActionGroup.of("Settings", action);
        Button button = ActionButtons.createMenuButton(settings, Icons.SETTINGS, 20);
        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(button), 200, 100));
        stage.show();
        try {
            button.fire();

            assertThat(Window.getWindows()).filteredOn(ContextMenu.class::isInstance)
                    .singleElement()
                    .satisfies(menu -> assertThat(((ContextMenu) menu).getItems())
                            .singleElement()
                            .satisfies(item -> assertThat(item.getText()).isEqualTo("Run")));
            assertThat(button.getTooltip().getText()).isEqualTo("Settings");

            settings.setText("Preferences");
            settings.getElements().add(ActionSeparator.INSTANCE);
            assertThat(button.getTooltip().getText()).isEqualTo("Preferences");
            assertThat(button.getAccessibleText()).isEqualTo("Preferences");
            assertThat(Window.getWindows()).filteredOn(ContextMenu.class::isInstance)
                    .singleElement()
                    .satisfies(menu -> assertThat(((ContextMenu) menu).getItems()).hasSize(2));

            // A click on the button, which owns the menu, does not hide the menu by itself
            button.fire();
            assertThat(Window.getWindows()).noneMatch(ContextMenu.class::isInstance);
            button.fire();
            assertThat(Window.getWindows()).filteredOn(ContextMenu.class::isInstance).hasSize(1);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Follows the group of a dropdown, its toggle actions and their state, as they change")
    void followsGroupOfDropdown() {
        SimpleObjectProperty<String> run = new SimpleObjectProperty<>("");
        Action showcase = Action.builder("run.showcase", "Showcase").selected(run.isEqualTo("showcase"))
                .handler(() -> run.set("showcase")).build();
        Action tests = Action.builder("run.tests", "All Tests").selected(run.isEqualTo("tests"))
                .handler(() -> run.set("tests")).build();
        ActionGroup configurations = ActionGroup.of("Run", showcase);
        Button button = ActionButtons.createDropdown(configurations);

        configurations.setText("Configurations");
        assertThat(button.getText()).isEqualTo("Configurations");
        assertThat(button.getTooltip().getText()).isEqualTo("Configurations");
        assertThat(button.getAccessibleText()).isEqualTo("Configurations");

        configurations.getElements().add(tests);
        tests.perform();
        assertThat(button.getText()).isEqualTo("All Tests");

        configurations.getElements().remove(tests);
        assertThat(button.getText()).isEqualTo("Configurations");
        showcase.perform();
        assertThat(button.getText()).isEqualTo("Showcase");
    }

    @Test
    @DisplayName("Opens the menu of a group from a dropdown, showing the toggle action selected or else the group")
    void opensGroupFromDropdown() {
        SimpleObjectProperty<String> run = new SimpleObjectProperty<>("");
        Action showcase = Action.builder("run.showcase", "Showcase").selected(run.isEqualTo("showcase"))
                .handler(() -> run.set("showcase")).build();
        Action tests = Action.builder("run.tests", "All Tests").selected(run.isEqualTo("tests"))
                .handler(() -> run.set("tests")).build();
        Button button = ActionButtons.createDropdown(ActionGroup.of("Run", showcase, ActionSeparator.INSTANCE, tests));

        assertThat(button.getStyleClass()).containsExactly("action-button", "dropdown-button");
        assertThat(button.getText()).isEqualTo("Run");
        assertThat(button.getGraphic()).isInstanceOfSatisfying(IconView.class,
                icon -> assertThat(icon.getIcon()).isEqualTo(Icons.CHEVRON_DOWN));
        assertThat(button.getTooltip().getText()).isEqualTo("Run");
        assertThat(button.isFocusTraversable()).isFalse();
        tests.perform();
        assertThat(button.getText()).isEqualTo("All Tests");

        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(button), 200, 100));
        stage.show();
        try {
            button.fire();
            assertThat(Window.getWindows()).filteredOn(ContextMenu.class::isInstance)
                    .singleElement()
                    .satisfies(menu -> assertThat(((ContextMenu) menu).getItems()).hasSize(3));
            button.fire();
            assertThat(Window.getWindows()).noneMatch(ContextMenu.class::isInstance);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Joins the button of an action to an arrow opening the menu of a group, while the action is disabled")
    void joinsActionToMenu() {
        SimpleBooleanProperty performed = new SimpleBooleanProperty();
        SimpleBooleanProperty running = new SimpleBooleanProperty();
        Action run = Action.builder("run.run", "Run").icon(Icons.RUN).disabled(running)
                .handler(() -> performed.set(true)).build();
        Action tests = Action.builder("run.tests", "Run All Tests").handler(() -> { }).build();
        ActionGroup options = ActionGroup.of("Run Options", tests);
        HBox split = ActionButtons.createSplit(run, options);

        assertThat(split.getStyleClass()).containsExactly("split-button");
        assertThat(split.getChildren()).hasSize(2);
        ButtonBase button = (ButtonBase) split.getChildren().getFirst();
        Button arrow = (Button) split.getChildren().getLast();
        assertThat(ActionButtons.getAction(button)).isSameAs(run);
        assertThat(button.getTooltip().getText()).isEqualTo("Run");
        assertThat(arrow.getStyleClass()).containsExactly("action-button", "split-arrow");
        assertThat(arrow.getGraphic()).isInstanceOfSatisfying(IconView.class,
                icon -> assertThat(icon.getIcon()).isEqualTo(Icons.CHEVRON_DOWN));
        assertThat(arrow.getTooltip().getText()).isEqualTo("Run Options");
        assertThat(arrow.getAccessibleText()).isEqualTo("Run Options");
        assertThat(arrow.isFocusTraversable()).isFalse();

        button.fire();
        assertThat(performed.get()).isTrue();
        options.setText("More Runs");
        assertThat(arrow.getTooltip().getText()).isEqualTo("More Runs");
        running.set(true);
        assertThat(button.isDisable()).isTrue();
        assertThat(arrow.isDisable()).isFalse();

        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(split), 200, 100));
        stage.show();
        try {
            assertThat(split.getHeight()).isEqualTo(button.getHeight());
            arrow.fire();
            assertThat(Window.getWindows()).filteredOn(ContextMenu.class::isInstance)
                    .singleElement()
                    .satisfies(menu -> {
                        assertThat(((ContextMenu) menu).getItems())
                                .singleElement()
                                .satisfies(item -> assertThat(item.getText()).isEqualTo("Run All Tests"));
                        // The menu lines up with the button rather than the arrow
                        assertThat(((ContextMenu) menu).getAnchorX())
                                .isCloseTo(button.localToScreen(0, 0).getX(), within(0.5));
                    });
            arrow.fire();
            assertThat(Window.getWindows()).noneMatch(ContextMenu.class::isInstance);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Makes a button of the application look as the buttons of actions, its text moving to its tooltip")
    void decoratesButtonOfApplication() {
        Button button = new Button("Save");
        ActionButtons.decorate(button, Icons.SAVE);

        assertThat(button.getStyleClass()).containsExactly("action-button");
        assertThat(button.getText()).isNull();
        assertThat(button.getTooltip().getText()).isEqualTo("Save");
        assertThat(button.getAccessibleText()).isEqualTo("Save");
        assertThat(button.getGraphic()).isInstanceOfSatisfying(IconView.class,
                icon -> assertThat(icon.getIcon()).isEqualTo(Icons.SAVE));
        assertThat(button.isFocusTraversable()).isFalse();

        Button withTooltip = new Button("Open");
        withTooltip.setTooltip(new Tooltip("Opens a file"));
        ActionButtons.decorate(withTooltip, Icons.OPEN);
        assertThat(withTooltip.getTooltip().getText()).isEqualTo("Opens a file");
    }

    @Test
    @DisplayName("Shows an action on a button the application created, as on one created for it")
    void showsActionOnButtonOfApplication() {
        SimpleBooleanProperty disabled = new SimpleBooleanProperty();
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH).disabled(disabled)
                .handler(() -> disabled.set(true)).build();
        Action run = Action.builder("test.run", "Run").handler(() -> { }).build();
        Button button = new Button("Refresh the records");

        ActionButtons.setAction(button, refresh);
        assertThat(ActionButtons.getAction(button)).isSameAs(refresh);
        assertThat(button.getStyleClass()).containsExactly("action-button");
        assertThat(button.getText()).isEmpty();
        assertThat(button.getGraphic()).isInstanceOf(IconView.class);
        assertThat(button.getTooltip().getText()).isEqualTo("Refresh");
        button.fire();
        assertThat(button.isDisable()).isTrue();

        ActionButtons.setAction(button, run);
        assertThat(button.getText()).isEqualTo("Run");
        assertThat(button.getGraphic()).isNull();
        assertThat(button.getAccessibleText()).isEqualTo("Run");
        assertThat(button.isDisable()).isFalse();
        assertThat(ActionButtons.getAction(new Button())).isNull();
    }

    @Test
    @DisplayName("Refuses a toggle action on a button, and another action on a toggle button")
    void refusesButtonOfOtherKind() {
        Action toggle = Action.builder("test.toggle", "Orders").selected(new SimpleBooleanProperty())
                .handler(() -> { }).build();
        Action run = Action.builder("test.run", "Run").handler(() -> { }).build();
        ToggleButton toggleButton = new ToggleButton();

        assertThatIllegalArgumentException().isThrownBy(() -> ActionButtons.setAction(new Button(), toggle))
                .withMessageContaining("test.toggle");
        assertThatIllegalArgumentException().isThrownBy(() -> ActionButtons.setAction(toggleButton, run))
                .withMessageContaining("test.run");
        ActionButtons.setAction(toggleButton, toggle);
        assertThat(ActionButtons.getAction(toggleButton)).isSameAs(toggle);
    }

    @Test
    @DisplayName("Stops following the toggle action a button showed before another one")
    void stopsFollowingFormerAction() {
        SimpleBooleanProperty orders = new SimpleBooleanProperty();
        SimpleBooleanProperty customers = new SimpleBooleanProperty(true);
        Action first = Action.builder("test.orders", "Orders").selected(orders).handler(() -> { }).build();
        Action second = Action.builder("test.customers", "Customers").selected(customers).handler(() -> { }).build();
        ToggleButton button = new ToggleButton();

        ActionButtons.setAction(button, first);
        ActionButtons.setAction(button, second);
        assertThat(button.isSelected()).isTrue();
        orders.set(true);
        orders.set(false);
        assertThat(button.isSelected()).isTrue();
        customers.set(false);
        assertThat(button.isSelected()).isFalse();
    }
}
