package com.chavaillaz.javafx.islands.action;

import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.control.EmptyState;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Action")
class ActionTest {

    private final AtomicInteger performed = new AtomicInteger();

    @Test
    @DisplayName("Runs its handler when performed")
    void runsHandler() {
        Action action = Action.builder("test.run", "Run").handler(performed::incrementAndGet).build();
        action.perform();

        assertThat(performed).hasValue(1);
        assertThat(action.getId()).isEqualTo("test.run");
        assertThat(action.getText()).isEqualTo("Run");
        assertThat(action.getIcon()).isNull();
        assertThat(action.getAccelerator()).isNull();
        assertThat(action.getDescription()).isNull();
        assertThat(action).hasToString("Action[test.run]");
    }

    @Test
    @DisplayName("Does nothing when performed while disabled")
    void ignoresPerformWhileDisabled() {
        SimpleBooleanProperty disabled = new SimpleBooleanProperty(true);
        Action action = Action.builder("test.run", "Run")
                .disabled(disabled)
                .handler(performed::incrementAndGet)
                .build();
        action.perform();
        assertThat(performed).hasValue(0);
        assertThat(action.isDisabled()).isTrue();

        disabled.set(false);
        action.perform();
        assertThat(performed).hasValue(1);
        assertThat(action.disabledProperty().get()).isFalse();
    }

    @Test
    @DisplayName("Reflects the state a toggle action toggles")
    void reflectsToggledState() {
        SimpleBooleanProperty shown = new SimpleBooleanProperty(true);
        Action action = Action.builder("test.toggle", "Show")
                .selected(shown)
                .handler(() -> shown.set(!shown.get()))
                .build();
        assertThat(action.isToggle()).isTrue();
        assertThat(action.isSelected()).isTrue();

        action.perform();
        assertThat(action.isSelected()).isFalse();
        assertThat(action.selectedProperty().get()).isFalse();
    }

    @Test
    @DisplayName("Is never selected when it toggles nothing")
    void isNeverSelectedWithoutState() {
        Action action = Action.builder("test.run", "Run").handler(performed::incrementAndGet).build();

        assertThat(action.isToggle()).isFalse();
        assertThat(action.isSelected()).isFalse();
    }

    @Test
    @DisplayName("Presents its text, shortcut and description in its tooltip")
    void presentsItselfInTooltip() {
        KeyCombination accelerator = keyCombination("Shortcut+R");
        Action action = Action.builder("test.refresh", "Refresh")
                .description("Loads the records again")
                .icon(Icons.REFRESH)
                .accelerator(accelerator)
                .handler(performed::incrementAndGet)
                .build();

        assertThat(action.tooltip())
                .isEqualTo("Refresh  " + accelerator.getDisplayText() + "\nLoads the records again");
        assertThat(action.getIcon()).isEqualTo(Icons.REFRESH);
        assertThat(action.getAccelerator()).isEqualTo(accelerator);
    }

    @Test
    @DisplayName("Holds none of the buttons and menu items showing a toggle action, which it outlives")
    void holdsNothingShowingIt() throws InterruptedException {
        SimpleBooleanProperty shown = new SimpleBooleanProperty();
        Action action = Action.builder("test.toggle", "Orders").selected(shown).handler(() -> { }).build();
        WeakReference<ButtonBase> button = new WeakReference<>(ActionButtons.create(action));
        WeakReference<MenuItem> item = new WeakReference<>(ActionMenus.createItem(action));

        for (int attempt = 0; attempt < 20 && (button.get() != null || item.get() != null); attempt++) {
            System.gc();
            Thread.sleep(20);
        }
        assertThat(button.get()).isNull();
        assertThat(item.get()).isNull();
        shown.set(true);
        assertThat(action.isSelected()).isTrue();
    }

    @Test
    @DisplayName("Needs a handler")
    void needsHandler() {
        Action.Builder builder = Action.builder("test.nothing", "Nothing");

        assertThatNullPointerException()
                .isThrownBy(builder::build)
                .withMessageContaining("test.nothing");
    }

    @Test
    @DisplayName("Needs an identifier, which the registry and the state of the window know it by")
    void needsIdentifier() {
        assertThatIllegalArgumentException().isThrownBy(() -> Action.builder(" ", "Nothing"));
        assertThatNullPointerException().isThrownBy(() -> Action.builder(null, "Nothing"));
    }

    @Test
    @DisplayName("Changes its shortcut once built, its menu items, tooltips and links following, keeping its default")
    void changesShortcut() {
        KeyCombination refreshKey = keyCombination("Shortcut+R");
        Action refresh = Action.builder("test.refresh", "Refresh").icon(Icons.REFRESH).accelerator(refreshKey)
                .handler(() -> { }).build();
        MenuItem item = ActionMenus.createItem(refresh);
        ButtonBase button = ActionButtons.create(refresh);
        EmptyState empty = new EmptyState();
        empty.getActions().add(refresh);
        new Scene(new StackPane(empty));
        empty.applyCss();

        KeyCombination other = keyCombination("F5");
        refresh.setAccelerator(other);
        assertThat(refresh.getAccelerator()).isEqualTo(other);
        assertThat(refresh.acceleratorProperty().get()).isEqualTo(other);
        assertThat(refresh.getDefaultAccelerator()).isEqualTo(refreshKey);
        assertThat(item.getAccelerator()).isEqualTo(other);
        assertThat(button.getTooltip().getText()).isEqualTo("Refresh  " + other.getDisplayText());
        assertThat(empty.lookupAll(".empty-state-shortcut")).singleElement()
                .satisfies(label -> assertThat(((Label) label).getText()).isEqualTo(other.getDisplayText()));

        refresh.setAccelerator(null);
        assertThat(item.getAccelerator()).isNull();
        assertThat(button.getTooltip().getText()).isEqualTo("Refresh");
        assertThat(empty.lookupAll(".empty-state-shortcut")).singleElement()
                .satisfies(label -> assertThat(((Label) label).getText()).isEmpty());
    }

    @Test
    @DisplayName("Follows the text it is given, as do its menu items, buttons and links")
    void followsText() {
        SimpleStringProperty title = new SimpleStringProperty("Orders");
        Action withIcon = Action.builder("test.orders", "Orders").text(title).icon(Icons.RECORDS)
                .handler(() -> { }).build();
        Action withoutIcon = Action.builder("test.refresh", "Refresh").text(title).handler(() -> { }).build();
        MenuItem item = ActionMenus.createItem(withIcon);
        ButtonBase iconButton = ActionButtons.create(withIcon);
        ButtonBase textButton = ActionButtons.create(withoutIcon);
        EmptyState empty = new EmptyState();
        empty.getActions().add(withIcon);
        new Scene(new StackPane(empty));
        empty.applyCss();

        title.set("Orders (3)");

        assertThat(withIcon.getText()).isEqualTo("Orders (3)");
        assertThat(withIcon.textProperty().get()).isEqualTo("Orders (3)");
        assertThat(item.getText()).isEqualTo("Orders (3)");
        assertThat(iconButton.getText()).isEmpty();
        assertThat(iconButton.getAccessibleText()).isEqualTo("Orders (3)");
        assertThat(iconButton.getTooltip().getText()).isEqualTo("Orders (3)");
        assertThat(textButton.getText()).isEqualTo("Orders (3)");
        assertThat(empty.lookupAll(".empty-state-action")).singleElement()
                .satisfies(link -> assertThat(((Hyperlink) link).getText()).isEqualTo("Orders (3)"));
    }

    @Test
    @DisplayName("Takes its identity from its constructor and its state from its properties, as FXML gives them")
    void takesStateFromProperties() {
        KeyCombination accelerator = keyCombination("Shortcut+R");
        Action action = new Action("test.refresh", "Refresh", Icons.REFRESH, accelerator, false);
        action.perform();

        action.setOnAction(event -> {
            assertThat(event.getSource()).isSameAs(action);
            performed.incrementAndGet();
        });
        action.setText("Reload");
        action.setDescription("Loads the records again");
        action.perform();
        assertThat(performed.get()).isEqualTo(1);
        assertThat(action.getDefaultAccelerator()).isEqualTo(accelerator);
        assertThat(action.tooltip()).startsWith("Reload").endsWith("Loads the records again");

        action.setDisabled(true);
        action.perform();
        assertThat(performed.get()).isEqualTo(1);

        Action toggle = new Action("test.wrap", "Word Wrap", null, null, true);
        toggle.setSelected(true);
        assertThat(toggle.isToggle()).isTrue();
        assertThat(toggle.isSelected()).isTrue();
        assertThat(toggle.getIcon()).isNull();
        assertThat(toggle.getOnAction()).isNull();
        assertThatIllegalArgumentException().isThrownBy(() -> new Action(" ", "Nothing", null, null, false));
    }
}
