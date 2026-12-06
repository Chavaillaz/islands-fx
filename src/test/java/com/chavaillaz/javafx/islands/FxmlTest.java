package com.chavaillaz.javafx.islands;

import static java.nio.charset.StandardCharsets.UTF_8;
import static javafx.scene.input.KeyCombination.keyCombination;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableView;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.action.ActionButtons;
import com.chavaillaz.javafx.islands.action.ActionMenus;
import com.chavaillaz.javafx.islands.control.Badge;
import com.chavaillaz.javafx.islands.control.Banner;
import com.chavaillaz.javafx.islands.control.Breadcrumbs;
import com.chavaillaz.javafx.islands.control.EmptyState;
import com.chavaillaz.javafx.islands.control.SegmentedButton;
import com.chavaillaz.javafx.islands.control.ToggleSwitch;
import com.chavaillaz.javafx.islands.control.Tone;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;
import com.chavaillaz.javafx.islands.workbench.ContentTabs;
import com.chavaillaz.javafx.islands.workbench.EditorTab;
import com.chavaillaz.javafx.islands.workbench.TitleWidget;
import com.chavaillaz.javafx.islands.workbench.ToolWindow;
import com.chavaillaz.javafx.islands.workbench.Workbench;

@ExtendWith(JavaFxExtension.class)
@DisplayName("FXML")
class FxmlTest {

    /** The FXML of the README, which every control it declares must load from. */
    private static final String FXML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <?import java.lang.String?>
            <?import javafx.scene.control.Button?>
            <?import javafx.scene.control.Label?>
            <?import javafx.scene.control.Menu?>
            <?import javafx.scene.control.TableView?>
            <?import javafx.scene.control.ToggleButton?>
            <?import javafx.scene.layout.VBox?>
            <?import com.chavaillaz.javafx.islands.action.Action?>
            <?import com.chavaillaz.javafx.islands.action.ActionButtons?>
            <?import com.chavaillaz.javafx.islands.action.ActionGroup?>
            <?import com.chavaillaz.javafx.islands.action.ActionMenus?>
            <?import com.chavaillaz.javafx.islands.action.ActionSeparator?>
            <?import com.chavaillaz.javafx.islands.control.Badge?>
            <?import com.chavaillaz.javafx.islands.control.Banner?>
            <?import com.chavaillaz.javafx.islands.control.Breadcrumbs?>
            <?import com.chavaillaz.javafx.islands.control.EmptyState?>
            <?import com.chavaillaz.javafx.islands.control.SegmentedButton?>
            <?import com.chavaillaz.javafx.islands.control.ToggleSwitch?>
            <?import com.chavaillaz.javafx.islands.icon.IconView?>
            <?import com.chavaillaz.javafx.islands.workbench.ContentTabs?>
            <?import com.chavaillaz.javafx.islands.workbench.EditorTab?>
            <?import com.chavaillaz.javafx.islands.workbench.TitleWidget?>
            <?import com.chavaillaz.javafx.islands.workbench.ToolWindow?>
            <?import com.chavaillaz.javafx.islands.workbench.Workbench?>
            <VBox xmlns:fx="http://javafx.com/fxml">
                <fx:define>
                    <Action fx:id="refresh" id="records.refresh" text="Refresh" icon="REFRESH" accelerator="Shortcut+R"
                            onAction="#refresh"/>
                    <Action fx:id="wrap" id="view.wrap" text="Word Wrap" toggle="true" onAction="#toggleWrap"/>
                    <ActionGroup fx:id="view" text="View">
                        <fx:reference source="refresh"/>
                        <ActionSeparator fx:constant="INSTANCE"/>
                        <fx:reference source="wrap"/>
                    </ActionGroup>
                </fx:define>
                <Workbench fx:id="workbench">
                    <toolWindows>
                        <ToolWindow id="records" title="Records" icon="RECORDS" accelerator="Shortcut+1">
                            <content>
                                <TableView fx:id="records"/>
                            </content>
                            <actions>
                                <fx:reference source="refresh"/>
                            </actions>
                        </ToolWindow>
                    </toolWindows>
                    <mainMenu>
                        <Menu ActionMenus.group="$view"/>
                    </mainMenu>
                    <ContentTabs>
                        <EditorTab text="SO-10042" pinned="true"/>
                        <EditorTab text="SO-10043">
                            <Label text="Grace Hopper"/>
                        </EditorTab>
                    </ContentTabs>
                </Workbench>
                <Button ActionButtons.action="$refresh"/>
                <TitleWidget title="Record Explorer"/>
                <IconView icon="SAVE" size="20"/>
                <Badge text="Paid" tone="SUCCESS"/>
                <Banner tone="WARNING" text="The records are two hours old"/>
                <ToggleSwitch text="Word wrap" selected="true"/>
                <SegmentedButton>
                    <ToggleButton text="List"/>
                    <ToggleButton text="Grid"/>
                </SegmentedButton>
                <EmptyState title="No record selected" text="Select a record to see its details here"/>
                <Breadcrumbs>
                    <String fx:value="Orders"/>
                    <String fx:value="SO-10042"/>
                </Breadcrumbs>
                <Button fx:id="saveButton" text="Save"/>
            </VBox>
            """;

    private final Controller controller = new Controller();
    private final FXMLLoader loader = new FXMLLoader();

    private VBox load() throws IOException {
        loader.setController(controller);
        return loader.load(new ByteArrayInputStream(FXML.getBytes(UTF_8)));
    }

    @Test
    @DisplayName("Loads the controls of the library as the README declares them")
    void loadsControlsOfReadme() throws IOException {
        VBox root = load();

        Workbench workbench = (Workbench) loader.getNamespace().get("workbench");
        assertThat(workbench.getContent()).isInstanceOfSatisfying(ContentTabs.class, tabs -> {
            assertThat(tabs.getTabs()).extracting(Tab::getText).containsExactly("SO-10042", "SO-10043");
            assertThat(((EditorTab) tabs.getTabs().getFirst()).isPinned()).isTrue();
            assertThat(tabs.getTabs().getLast().getContent()).isInstanceOfSatisfying(Label.class,
                    label -> assertThat(label.getText()).isEqualTo("Grace Hopper"));
        });
        assertThat(root.getChildren().get(2)).isInstanceOfSatisfying(TitleWidget.class,
                title -> assertThat(title.getTitle()).isEqualTo("Record Explorer"));
        assertThat(root.getChildren().get(3)).isInstanceOfSatisfying(IconView.class, icon -> {
            assertThat(icon.getIcon()).isEqualTo(Icons.SAVE);
            assertThat(icon.getSize()).isEqualTo(20);
        });
        assertThat(root.getChildren().get(4)).isInstanceOfSatisfying(Badge.class,
                badge -> assertThat(badge.getTone()).isEqualTo(Tone.SUCCESS));
        assertThat(root.getChildren().get(5)).isInstanceOfSatisfying(Banner.class, banner -> {
            assertThat(banner.getTone()).isEqualTo(Tone.WARNING);
            assertThat(banner.getText()).isEqualTo("The records are two hours old");
        });
        assertThat(root.getChildren().get(6)).isInstanceOfSatisfying(ToggleSwitch.class,
                toggle -> assertThat(toggle.isSelected()).isTrue());
        assertThat(root.getChildren().get(7)).isInstanceOfSatisfying(SegmentedButton.class,
                segmented -> assertThat(segmented.getButtons()).extracting(ToggleButton::getText)
                        .containsExactly("List", "Grid"));
        assertThat(root.getChildren().get(8)).isInstanceOfSatisfying(EmptyState.class,
                empty -> assertThat(empty.getTitle()).isEqualTo("No record selected"));
        assertThat(root.getChildren().get(9)).isInstanceOf(Breadcrumbs.class);
        assertThat(((Breadcrumbs<?>) root.getChildren().get(9)).getItems()).hasToString("[Orders, SO-10042]");
    }

    @Test
    @DisplayName("Loads the actions, groups and tool windows of the README, shown by the menus and buttons it declares")
    void loadsActionsOfReadme() throws IOException {
        VBox root = load();
        Map<String, Object> namespace = loader.getNamespace();
        Action refresh = (Action) namespace.get("refresh");
        Action wrap = (Action) namespace.get("wrap");
        Workbench workbench = (Workbench) namespace.get("workbench");

        assertThat(refresh.getId()).isEqualTo("records.refresh");
        assertThat(refresh.getText()).isEqualTo("Refresh");
        assertThat(refresh.getIcon()).isEqualTo(Icons.REFRESH);
        assertThat(refresh.getDefaultAccelerator()).isEqualTo(keyCombination("Shortcut+R"));
        assertThat(refresh.isToggle()).isFalse();
        refresh.perform();
        assertThat(controller.refreshed).isEqualTo(1);
        assertThat(wrap.isToggle()).isTrue();
        wrap.perform();
        assertThat(wrap.isSelected()).isTrue();

        ToolWindow records = workbench.getToolWindow("records");
        assertThat(records).isNotNull();
        assertThat(records.getTitle()).isEqualTo("Records");
        assertThat(records.getIcon()).isEqualTo(Icons.RECORDS);
        assertThat(records.getContent()).isSameAs(namespace.get("records")).isInstanceOf(TableView.class);
        assertThat(records.getActions()).containsExactly(refresh);
        assertThat(records.getToggleAction().getDefaultAccelerator())
                .isEqualTo(keyCombination("Shortcut+1"));
        assertThat(workbench.getMainMenu()).singleElement().satisfies(menu -> {
            assertThat(ActionMenus.getGroup(menu)).isSameAs(namespace.get("view"));
            assertThat(menu.getText()).isEqualTo("View");
            assertThat(menu.getItems()).extracting(ActionMenus::getAction).containsExactly(refresh, null, wrap);
        });
        assertThat(root.getChildren().get(1)).isInstanceOfSatisfying(Button.class, button -> {
            assertThat(ActionButtons.getAction(button)).isSameAs(refresh);
            assertThat(button.getGraphic()).isInstanceOf(IconView.class);
            button.fire();
        });
        assertThat(controller.refreshed).isEqualTo(2);
    }

    /**
     * The controller of the FXML of the README, whose methods its actions perform.
     */
    public static final class Controller {

        private int refreshed;

        /**
         * Counts the refreshes asked.
         */
        public void refresh() {
            refreshed++;
        }

        /**
         * Toggles the action performed, which holds the state it shows.
         *
         * @param event the event of the action
         */
        public void toggleWrap(ActionEvent event) {
            Action wrap = (Action) event.getSource();
            wrap.setSelected(!wrap.isSelected());
        }
    }
}
