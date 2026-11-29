package com.chavaillaz.javafx.islands.workbench;

import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import javafx.scene.Node;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ToolWindow")
class ToolWindowTest {

    @Test
    @DisplayName("Docks showing on the left at the default width unless told otherwise")
    void docksOnLeftByDefault() {
        StackPane content = new StackPane();
        ToolWindow toolWindow = ToolWindow.builder("records", "Orders", Icons.RECORDS, content).build();

        assertThat(toolWindow.getId()).isEqualTo("records");
        assertThat(toolWindow.getTitle()).isEqualTo("Orders");
        assertThat(toolWindow.getIcon()).isEqualTo(Icons.RECORDS);
        assertThat(toolWindow.getContent()).isSameAs(content);
        assertThat(toolWindow.getAnchor()).isEqualTo(ToolWindowAnchor.LEFT);
        assertThat(toolWindow.getWidth()).isEqualTo(ToolWindow.DEFAULT_WIDTH);
        assertThat(toolWindow.isVisible()).isTrue();
        assertThat(toolWindow.getActions()).isEmpty();
        assertThat(toolWindow.getToggleAction().getAccelerator()).isNull();
    }

    @Test
    @DisplayName("Shows and hides through its toggle action, which reflects whether it shows")
    void togglesThroughItsAction() {
        KeyCombination accelerator = keyCombination("Shortcut+1");
        Action refresh = Action.builder("test.refresh", "Refresh").handler(() -> { }).build();
        ToolWindow toolWindow = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane())
                .anchor(ToolWindowAnchor.RIGHT)
                .width(300)
                .accelerator(accelerator)
                .actions(refresh)
                .build();
        Action toggle = toolWindow.getToggleAction();

        assertThat(toolWindow.getAnchor()).isEqualTo(ToolWindowAnchor.RIGHT);
        assertThat(toolWindow.getWidth()).isEqualTo(300);
        assertThat(toolWindow.getActions()).containsExactly(refresh);
        assertThat(toggle.getText()).isEqualTo("Orders");
        assertThat(toggle.getAccelerator()).isEqualTo(accelerator);
        assertThat(toggle.isSelected()).isTrue();

        toggle.perform();
        assertThat(toolWindow.isVisible()).isFalse();
        assertThat(toggle.isSelected()).isFalse();

        toggle.perform();
        assertThat(toolWindow.visibleProperty().get()).isTrue();
    }

    @Test
    @DisplayName("Needs an identifier, which its state is saved under")
    void needsIdentifier() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> ToolWindow.builder("", "Orders", Icons.RECORDS, new StackPane()));
    }

    @Test
    @DisplayName("Hides through its hide action")
    void hidesThroughItsAction() {
        ToolWindow toolWindow = ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build();
        toolWindow.getHideAction().perform();
        toolWindow.getHideAction().perform();

        assertThat(toolWindow.isVisible()).isFalse();
        assertThat(toolWindow.getHideAction().getIcon()).isEqualTo(Icons.HIDE);
    }

    @Test
    @DisplayName("Renames itself, the text and description of its toggle action following")
    void renamesItself() {
        ToolWindow toolWindow = ToolWindow.builder("problems", "Problems", Icons.WARNING, new StackPane()).build();
        toolWindow.setTitle("Problems (3)");

        assertThat(toolWindow.getTitle()).isEqualTo("Problems (3)");
        assertThat(toolWindow.titleProperty().get()).isEqualTo("Problems (3)");
        assertThat(toolWindow.getToggleAction().getText()).isEqualTo("Problems (3)");
        assertThat(toolWindow.getToggleAction().getDescription()).contains("Problems (3)");

        // Such as when bound to a value missing
        toolWindow.titleProperty().set(null);
        assertThat(toolWindow.getTitle()).isEmpty();
        assertThat(toolWindow.getToggleAction().getDescription()).doesNotContain("null");
    }

    @Test
    @DisplayName("Creates a content given as a supplier once, when told to, the content given then kept")
    void createsContentOnce() {
        ToolWindow toolWindow = ToolWindow.builder("log", "Log", Icons.LIST, StackPane::new).build();
        assertThat(toolWindow.getContent()).isNull();

        toolWindow.createContent();
        Node created = toolWindow.getContent();
        assertThat(created).isInstanceOf(StackPane.class);
        toolWindow.createContent();
        assertThat(toolWindow.getContent()).isSameAs(created);

        toolWindow.setContent(null);
        toolWindow.createContent();
        assertThat(toolWindow.getContent()).isNull();
    }

    @Test
    @DisplayName("Tells a supplier giving no content")
    void tellsMissingContent() {
        ToolWindow toolWindow = ToolWindow.builder("log", "Log", Icons.LIST, () -> null).build();

        assertThatNullPointerException().isThrownBy(toolWindow::createContent).withMessageContaining("log");
    }

    @Test
    @DisplayName("Takes its identity from its constructor, as FXML gives it, its content and actions afterwards")
    void takesIdentityFromConstructor() {
        KeyCombination accelerator = keyCombination("Shortcut+9");
        ToolWindow toolWindow = new ToolWindow("log", "Log", Icons.LIST, accelerator);
        StackPane content = new StackPane();
        toolWindow.setContent(content);

        assertThat(toolWindow.getContent()).isSameAs(content);
        assertThat(toolWindow.getAnchor()).isEqualTo(ToolWindowAnchor.LEFT);
        assertThat(toolWindow.getWidth()).isEqualTo(ToolWindow.DEFAULT_WIDTH);
        assertThat(toolWindow.getHeight()).isEqualTo(ToolWindow.DEFAULT_HEIGHT);
        assertThat(toolWindow.getToggleAction().getId()).isEqualTo("log.toggle");
        assertThat(toolWindow.getToggleAction().getIcon()).isEqualTo(Icons.LIST);
        assertThat(toolWindow.getToggleAction().getDefaultAccelerator()).isEqualTo(accelerator);
        toolWindow.setTitle("Log (2)");
        assertThat(toolWindow.getToggleAction().getText()).isEqualTo("Log (2)");
        toolWindow.getToggleAction().perform();
        assertThat(toolWindow.isVisible()).isFalse();
        assertThatIllegalArgumentException().isThrownBy(() -> new ToolWindow("", "Log", Icons.LIST, null));
    }
}
