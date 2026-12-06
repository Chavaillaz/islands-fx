package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionGroup;
import com.chavaillaz.javafx.islands.action.ActionMenus;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.internal.Texts;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Search of the actions")
class ActionSearchTest {

    private final Stage stage = new Stage();

    @AfterEach
    void hideStage() {
        stage.hide();
    }

    @Test
    @DisplayName("Finds the actions holding every word typed, those starting with it first, whatever case and accents")
    void findsBestMatchesFirst() {
        ActionSearch.Entry formatting = entry("Reformat Code", "Code", null);
        ActionSearch.Entry refresh = entry("Refresh", "File", null);
        ActionSearch.Entry areas = entry("Show Areas", "", null);
        ActionSearch.Entry expand = entry("Expand All", "", "Expands every node of the tree");
        ActionSearch.Entry theme = entry("Thème", "View", null);
        List<ActionSearch.Entry> entries = List.of(areas, formatting, refresh, expand, theme);

        assertThat(ActionSearch.filter(entries, "re")).containsExactly(formatting, refresh, areas, expand);
        assertThat(ActionSearch.filter(entries, "NODE")).containsExactly(expand);
        assertThat(ActionSearch.filter(entries, "view theme")).containsExactly(theme);
        assertThat(ActionSearch.filter(entries, "  ")).isEqualTo(entries);
        // An accent typed alone counts for nothing, rather than for an empty word every text starts with
        assertThat(ActionSearch.filter(entries, "\u0301 re")).containsExactly(formatting, refresh, areas, expand);
        assertThat(ActionSearch.filter(entries, "nothing")).isEmpty();
    }

    @Test
    @DisplayName("Opens over the window from its action, performing the action chosen with the keyboard")
    void performsActionChosen() {
        SimpleBooleanProperty opened = new SimpleBooleanProperty();
        Workbench workbench = new Workbench(false);
        workbench.getToolWindows().add(ToolWindow.builder("records", "Orders", Icons.RECORDS, new StackPane()).build());
        workbench.getMainMenu().setAll(ActionMenus.createMenus(List.of(ActionGroup.of("File",
                Action.builder("file.open", "Open…").handler(() -> opened.set(true)).build()))));
        show(workbench);
        ActionSearch search = workbench.getSearch();

        workbench.getSearchAction().perform();
        assertThat(search.isOpen()).isTrue();
        assertThat(search.getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("Open…", "Orders");
        assertThat(search.getList().getItems().getFirst().path()).isEqualTo("File");

        TextField field = search.getField();
        field.setText("ord");
        assertThat(search.getList().getItems()).extracting(entry -> entry.action().getText()).containsExactly("Orders");
        press(field, KeyCode.ENTER);
        assertThat(search.isOpen()).isFalse();
        assertThat(workbench.getToolWindows().getFirst().isVisible()).isFalse();

        workbench.getSearchAction().perform();
        press(field, KeyCode.DOWN);
        press(field, KeyCode.UP);
        press(field, KeyCode.ENTER);
        assertThat(opened.get()).isTrue();
    }

    @Test
    @DisplayName("Closes on the escape key, the focus going back where it was")
    void closesOnEscape() {
        Workbench workbench = new Workbench(false);
        TextField editor = new TextField();
        workbench.setContent(editor);
        show(workbench);
        editor.requestFocus();

        workbench.getSearchAction().perform();
        workbench.getSearchAction().perform();
        assertThat(workbench.getSearch().getField().isFocused()).isTrue();
        press(workbench.getSearch().getField(), KeyCode.ESCAPE);

        assertThat(workbench.getSearch().isOpen()).isFalse();
        assertThat(editor.isFocused()).isTrue();
    }

    @Test
    @DisplayName("Keeps the focus on the tab key, and closes once the focus goes elsewhere, leaving it there")
    void closesOnceFocusLeaves() {
        Workbench workbench = new Workbench(false);
        TextField editor = new TextField();
        workbench.setContent(editor);
        show(workbench);
        workbench.getSearchAction().perform();
        TextField field = workbench.getSearch().getField();

        press(field, KeyCode.TAB);
        assertThat(workbench.getSearch().isOpen()).isTrue();
        assertThat(field.isFocused()).isTrue();

        editor.requestFocus();
        assertThat(workbench.getSearch().isOpen()).isFalse();
        assertThat(editor.isFocused()).isTrue();
    }

    @Test
    @DisplayName("Finds the items of the menus the application made, choosing them as a click does")
    void findsItemsOfApplication() {
        CheckMenuItem wrap = new CheckMenuItem("Word Wrap");
        MenuItem untitled = new MenuItem();
        Workbench workbench = new Workbench(false);
        workbench.getMainMenu().add(new Menu("View", null, new Menu("Editor", null, wrap, untitled)));

        assertThat(workbench.getActionRegistry().searchEntries(null)).singleElement().satisfies(entry -> {
            assertThat(entry.path()).isEqualTo("View › Editor");
            assertThat(entry.action().isToggle()).isTrue();
            entry.action().perform();
        });
        assertThat(wrap.isSelected()).isTrue();
    }

    @Test
    @DisplayName("Shows the items of the application as their menus do, without the mark of their mnemonic")
    void showsItemsWithoutMnemonics() {
        MenuItem open = new MenuItem("_Open");
        MenuItem literal = new MenuItem("snake_case");
        literal.setMnemonicParsing(false);
        Workbench workbench = new Workbench(false);
        workbench.getMainMenu().add(new Menu("_File", null, open, literal));

        assertThat(workbench.getActionRegistry().searchEntries(null))
                .extracting(entry -> entry.action().getText() + " in " + entry.path())
                .containsExactly("Open in File", "snake_case in File");
        open.setText("_Open…");
        assertThat(workbench.getActionRegistry().searchEntries(null).getFirst().action().getText())
                .isEqualTo("Open…");
    }

    @Test
    @DisplayName("Takes the first mnemonic out of a text as JavaFX does")
    void takesFirstMnemonicOut() {
        assertThat(ActionRegistry.withoutMnemonic("_Open")).isEqualTo("Open");
        assertThat(ActionRegistry.withoutMnemonic("Save__As _Copy__Of")).isEqualTo("Save_As Copy__Of");
        assertThat(ActionRegistry.withoutMnemonic("Export_(E)…")).isEqualTo("Export…");
        assertThat(ActionRegistry.withoutMnemonic("Line_ end_")).isEqualTo("Line_ end_");
    }

    @Test
    @DisplayName("Finds the actions of the part of the window the focus stood in, and the menus added once open")
    void findsActionsOfFocusAndLaterMenus() {
        Workbench workbench = new Workbench(false);
        TextField editor = new TextField();
        StackPane part = new StackPane(editor);
        ActionRegistry.getContextActions(part)
                .add(Action.builder("editor.format", "Format").handler(() -> { }).build());
        workbench.setContent(part);
        Button elsewhere = new Button("Elsewhere");
        workbench.getMainToolbar().getRightItems().add(elsewhere);
        show(workbench);
        workbench.getMainMenu().add(new Menu("Code", null, new MenuItem("Reformat")));

        editor.requestFocus();
        workbench.getSearchAction().perform();
        assertThat(workbench.getSearch().getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("Reformat", "Format");
        press(workbench.getSearch().getField(), KeyCode.ESCAPE);

        elsewhere.requestFocus();
        workbench.getSearchAction().perform();
        assertThat(workbench.getSearch().getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("Reformat");
    }

    @Test
    @DisplayName("Lists what the providers find after the actions, once words are typed, leaving out those failing")
    void listsWhatProvidersFind() {
        SimpleStringProperty opened = new SimpleStringProperty("");
        List<String> asked = new ArrayList<>();
        Map<String, String> orders = Map.of("SO-10042", "Acme", "SO-10043", "Globex");
        Action export = Action.builder("orders.export", "Export Orders").handler(() -> { }).build();
        Workbench workbench = new Workbench(false);
        workbench.getActionRegistry().getActions().add(export);
        show(workbench);
        ActionSearch search = workbench.getSearch();
        TextField field = search.getField();

        workbench.getSearchAction().perform();
        assertThat(field.getPromptText()).isEqualTo(Texts.get("search.prompt"));
        assertThat(((Label) search.getList().getPlaceholder()).getText()).isEqualTo(Texts.get("search.none"));
        press(field, KeyCode.ESCAPE);

        workbench.getSearchProviders().add(query -> {
            throw new IllegalStateException("Offline");
        });
        workbench.getSearchProviders().add(query -> {
            asked.add(query);
            String words = query.toLowerCase(Locale.ROOT);
            return orders.keySet().stream().sorted()
                    .filter(number -> number.toLowerCase(Locale.ROOT).contains(words)
                            || orders.get(number).toLowerCase(Locale.ROOT).contains(words))
                    .map(number -> Action.builder("orders.open." + number, number).description(orders.get(number))
                            .handler(() -> opened.set(number)).build())
                    .toList();
        });
        // An action the search lists already is listed once
        workbench.getSearchProviders().add(query -> query.contains("xport") ? List.of(export) : List.of());

        workbench.getSearchAction().perform();
        assertThat(field.getPromptText()).isEqualTo(Texts.get("search.anything"));
        assertThat(((Label) search.getList().getPlaceholder()).getText()).isEqualTo(Texts.get("search.nothing"));
        assertThat(asked).isEmpty();
        assertThat(search.getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("Export Orders");

        field.setText(" 1004 ");
        assertThat(asked).containsExactly("1004");
        assertThat(search.getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("SO-10042", "SO-10043");
        field.setText("export");
        assertThat(search.getList().getItems()).extracting(entry -> entry.action().getText())
                .containsExactly("Export Orders");

        field.setText("acme");
        press(field, KeyCode.ENTER);
        assertThat(search.isOpen()).isFalse();
        assertThat(opened.get()).isEqualTo("SO-10042");
    }

    private void show(Workbench workbench) {
        Scene scene = workbench.createScene(stage);
        stage.setWidth(900);
        stage.setHeight(600);
        stage.show();
        scene.getRoot().applyCss();
        scene.getRoot().layout();
    }

    private static void press(TextField field, KeyCode key) {
        field.fireEvent(new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
    }

    private static ActionSearch.Entry entry(String text, String path, String description) {
        Action.Builder builder = Action.builder("test." + text, text).handler(() -> { });
        if (description != null) {
            builder.description(description);
        }
        return new ActionSearch.Entry(builder.build(), path);
    }
}
