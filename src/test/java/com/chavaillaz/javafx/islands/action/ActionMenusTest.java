package com.chavaillaz.javafx.islands.action;

import static java.util.Comparator.comparing;
import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.lang.ref.WeakReference;
import java.util.List;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Scene;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("ActionMenus")
class ActionMenusTest {

    private final SimpleBooleanProperty disabled = new SimpleBooleanProperty();
    private final SimpleBooleanProperty shown = new SimpleBooleanProperty(true);
    private final KeyCombination accelerator = keyCombination("Shortcut+R");
    private final Action refresh = Action.builder("test.refresh", "Refresh")
            .icon(Icons.REFRESH)
            .accelerator(accelerator)
            .disabled(disabled)
            .handler(() -> { })
            .build();
    private final Action toggle = Action.builder("test.toggle", "Orders")
            .selected(shown)
            .handler(() -> shown.set(!shown.get()))
            .build();

    @Test
    @DisplayName("Shows an action as an item with its text, icon and shortcut, disabled along with it")
    void showsActionAsItem() {
        MenuItem item = ActionMenus.createItem(refresh);

        assertThat(item.getText()).isEqualTo("Refresh");
        assertThat(item.getAccelerator()).isEqualTo(accelerator);
        assertThat(item.getGraphic()).isInstanceOfSatisfying(IconView.class,
                icon -> assertThat(icon.getIcon()).isEqualTo(Icons.REFRESH));
        assertThat(item.isDisable()).isFalse();

        disabled.set(true);
        assertThat(item.isDisable()).isTrue();
    }

    @Test
    @DisplayName("Shows a toggle action as a check item reflecting its state")
    void showsToggleActionAsCheckItem() {
        MenuItem item = ActionMenus.createItem(toggle);

        assertThat(item).isInstanceOfSatisfying(CheckMenuItem.class, checkItem -> {
            assertThat(checkItem.isSelected()).isTrue();
            shown.set(false);
            assertThat(checkItem.isSelected()).isFalse();
            checkItem.fire();
            assertThat(shown.get()).isTrue();
            assertThat(checkItem.isSelected()).isTrue();
        });
    }

    @Test
    @DisplayName("Performs the action of an item when chosen")
    void performsActionWhenChosen() {
        SimpleBooleanProperty performed = new SimpleBooleanProperty();
        MenuItem item = ActionMenus.createItem(Action.builder("test.run", "Run")
                .handler(() -> performed.set(true))
                .build());
        item.fire();

        assertThat(performed.get()).isTrue();
        assertThat(item.getGraphic()).isNull();
    }

    @Test
    @DisplayName("Shows a group as a menu, holding its separators and submenus")
    void showsGroupAsMenu() {
        ActionGroup group = ActionGroup.of("View",
                ActionGroup.of("Tool Windows", toggle),
                ActionSeparator.INSTANCE,
                refresh);
        List<Menu> menus = ActionMenus.createMenus(List.of(group));

        assertThat(menus).singleElement().satisfies(menu -> {
            assertThat(menu.getText()).isEqualTo("View");
            assertThat(menu.getItems()).hasSize(3);
            assertThat(menu.getItems().get(0)).isInstanceOfSatisfying(Menu.class,
                    submenu -> assertThat(submenu.getItems()).singleElement()
                            .extracting(MenuItem::getText).isEqualTo("Orders"));
            assertThat(menu.getItems().get(1)).isInstanceOf(SeparatorMenuItem.class);
            assertThat(menu.getItems().get(2).getText()).isEqualTo("Refresh");
        });
    }

    @Test
    @DisplayName("Follows the text and elements of a group as they change")
    void followsGroupChanging() {
        Action open = Action.builder("test.open", "Open").handler(() -> { }).build();
        Action close = Action.builder("test.close", "Close").handler(() -> { }).build();
        ActionGroup recent = ActionGroup.of("Recent", open);
        Menu menu = ActionMenus.createMenu(recent);
        MenuItem openItem = menu.getItems().getFirst();

        recent.setText("Recent Files");
        recent.getElements().addAll(ActionSeparator.INSTANCE, refresh);
        assertThat(menu.getText()).isEqualTo("Recent Files");
        assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(open, null, refresh);

        recent.getElements().set(2, close);
        recent.getElements().remove(ActionSeparator.INSTANCE);
        assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(open, close);

        assertThat(menu.getItems().getFirst()).isSameAs(openItem);

        recent.getElements().sort(comparing(element -> element == close ? 0 : 1));
        assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(close, open);
    }

    @Test
    @DisplayName("Follows a group in a submenu and in a context menu")
    void followsGroupInSubmenuAndContextMenu() {
        ActionGroup recent = ActionGroup.of("Recent");
        Menu file = ActionMenus.createMenu(ActionGroup.of("File", recent));
        ContextMenu context = ActionMenus.createContextMenu(recent);

        recent.getElements().add(refresh);
        assertThat(((Menu) file.getItems().getFirst()).getItems()).extracting(ActionMenus::getAction)
                .containsExactly(refresh);
        assertThat(context.getItems()).extracting(ActionMenus::getAction).containsExactly(refresh);
    }

    @Test
    @DisplayName("Lets a menu go while its group lives on")
    void letsMenuGo() throws InterruptedException {
        ActionGroup recent = ActionGroup.of("Recent", refresh);
        WeakReference<Menu> menu = new WeakReference<>(ActionMenus.createMenu(recent));

        for (int attempt = 0; attempt < 20 && menu.get() != null; attempt++) {
            System.gc();
            Thread.sleep(10);
        }
        assertThat(menu.get()).isNull();
        recent.getElements().add(toggle);
    }

    @Test
    @DisplayName("Lets an action removed from its group go, though a hidden menu keeps the nodes of its item")
    void letsActionsRemovedGo() throws InterruptedException {
        Action removed = Action.builder("test.removed", "Removed").handler(() -> { }).build();
        ActionGroup edit = ActionGroup.of("Edit", refresh, removed);
        ContextMenu menu = ActionMenus.createContextMenu(edit);
        Stage stage = new Stage();
        stage.setScene(new Scene(new StackPane(), 200, 200));
        stage.show();
        try {
            menu.show(stage);
            menu.hide();
            edit.getElements().remove(removed);

            WeakReference<Action> released = new WeakReference<>(removed);
            removed = null;
            for (int attempt = 0; attempt < 20 && released.get() != null; attempt++) {
                System.gc();
                Thread.sleep(20);
            }
            assertThat(released.get()).isNull();
            assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(refresh);
        } finally {
            stage.hide();
        }
    }

    @Test
    @DisplayName("Refuses a group holding nothing for an element")
    void refusesNullElement() {
        ActionGroup group = ActionGroup.of("View");

        assertThatNullPointerException().isThrownBy(() -> group.getElements().add(null));
        assertThatNullPointerException().isThrownBy(() -> ActionGroup.of("View", refresh, null));
        assertThat(group.getElements()).isEmpty();
        assertThat(group).hasToString("ActionGroup[View]");
    }

    @Test
    @DisplayName("Shows an action on an item the application created, refusing an item of another kind")
    void showsActionOnItemOfApplication() {
        MenuItem item = new MenuItem("Refresh the records");
        CheckMenuItem checkItem = new CheckMenuItem();

        ActionMenus.setAction(item, refresh);
        ActionMenus.setAction(checkItem, toggle);
        assertThat(ActionMenus.getAction(item)).isSameAs(refresh);
        assertThat(item.getText()).isEqualTo("Refresh");
        assertThat(item.getAccelerator()).isEqualTo(accelerator);
        assertThat(item.getGraphic()).isInstanceOf(IconView.class);
        assertThat(checkItem.isSelected()).isTrue();
        assertThatIllegalArgumentException().isThrownBy(() -> ActionMenus.setAction(new MenuItem(), toggle))
                .withMessageContaining("test.toggle");
        assertThatIllegalArgumentException().isThrownBy(() -> ActionMenus.setAction(new CheckMenuItem(), refresh))
                .withMessageContaining("test.refresh");
        assertThatIllegalArgumentException().isThrownBy(() -> ActionMenus.setAction(new Menu(), refresh));
    }

    @Test
    @DisplayName("Shows a group on a menu the application created, following the last group it was given")
    void showsGroupOnMenuOfApplication() {
        ActionGroup file = ActionGroup.of("File", refresh);
        ActionGroup view = ActionGroup.of("View", toggle);
        Menu menu = new Menu("Menu");

        ActionMenus.setGroup(menu, file);
        assertThat(ActionMenus.getGroup(menu)).isSameAs(file);
        assertThat(menu.getText()).isEqualTo("File");
        assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(refresh);

        ActionMenus.setGroup(menu, view);
        file.getElements().add(toggle);
        view.getElements().add(refresh);
        assertThat(menu.getText()).isEqualTo("View");
        assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(toggle, refresh);
        assertThat(ActionMenus.getGroup(new Menu())).isNull();
    }
}
