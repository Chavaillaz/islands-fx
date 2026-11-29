package com.chavaillaz.fx.islands;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.fx.islands.control.Badge;
import com.chavaillaz.fx.islands.control.Banner;
import com.chavaillaz.fx.islands.control.EmptyState;
import com.chavaillaz.fx.islands.control.SegmentedButton;
import com.chavaillaz.fx.islands.control.ToggleSwitch;
import com.chavaillaz.fx.islands.control.Tone;
import com.chavaillaz.fx.islands.icon.IconView;
import com.chavaillaz.fx.islands.icon.Icons;
import com.chavaillaz.fx.islands.workbench.ContentTabs;
import com.chavaillaz.fx.islands.workbench.EditorTab;
import com.chavaillaz.fx.islands.workbench.TitleWidget;
import com.chavaillaz.fx.islands.workbench.Workbench;

@ExtendWith(JavaFxExtension.class)
@DisplayName("FXML")
class FxmlTest {

    /** The FXML of the README, which every control it declares must load from. */
    private static final String FXML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <?import javafx.scene.control.Button?>
            <?import javafx.scene.control.Label?>
            <?import javafx.scene.control.ToggleButton?>
            <?import javafx.scene.layout.VBox?>
            <?import com.chavaillaz.fx.islands.control.Badge?>
            <?import com.chavaillaz.fx.islands.control.Banner?>
            <?import com.chavaillaz.fx.islands.control.EmptyState?>
            <?import com.chavaillaz.fx.islands.control.SegmentedButton?>
            <?import com.chavaillaz.fx.islands.control.ToggleSwitch?>
            <?import com.chavaillaz.fx.islands.icon.IconView?>
            <?import com.chavaillaz.fx.islands.workbench.ContentTabs?>
            <?import com.chavaillaz.fx.islands.workbench.EditorTab?>
            <?import com.chavaillaz.fx.islands.workbench.TitleWidget?>
            <?import com.chavaillaz.fx.islands.workbench.Workbench?>
            <VBox xmlns:fx="http://javafx.com/fxml">
                <Workbench fx:id="workbench">
                    <ContentTabs>
                        <EditorTab text="SO-10042" pinned="true"/>
                        <EditorTab text="SO-10043">
                            <Label text="Grace Hopper"/>
                        </EditorTab>
                    </ContentTabs>
                </Workbench>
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
                <Button fx:id="saveButton" text="Save"/>
            </VBox>
            """;

    @Test
    @DisplayName("Loads the controls of the library as the README declares them")
    void loadsControlsOfReadme() throws IOException {
        FXMLLoader loader = new FXMLLoader();
        VBox root = loader.load(new ByteArrayInputStream(FXML.getBytes(StandardCharsets.UTF_8)));

        Workbench workbench = (Workbench) loader.getNamespace().get("workbench");
        assertThat(workbench.getContent()).isInstanceOfSatisfying(ContentTabs.class, tabs -> {
            assertThat(tabs.getTabs()).extracting(Tab::getText).containsExactly("SO-10042", "SO-10043");
            assertThat(((EditorTab) tabs.getTabs().getFirst()).isPinned()).isTrue();
            assertThat(tabs.getTabs().getLast().getContent()).isInstanceOfSatisfying(Label.class,
                    label -> assertThat(label.getText()).isEqualTo("Grace Hopper"));
        });
        assertThat(root.getChildren().get(1)).isInstanceOfSatisfying(TitleWidget.class,
                title -> assertThat(title.getTitle()).isEqualTo("Record Explorer"));
        assertThat(root.getChildren().get(2)).isInstanceOfSatisfying(IconView.class, icon -> {
            assertThat(icon.getIcon()).isEqualTo(Icons.SAVE);
            assertThat(icon.getSize()).isEqualTo(20);
        });
        assertThat(root.getChildren().get(3)).isInstanceOfSatisfying(Badge.class,
                badge -> assertThat(badge.getTone()).isEqualTo(Tone.SUCCESS));
        assertThat(root.getChildren().get(4)).isInstanceOfSatisfying(Banner.class, banner -> {
            assertThat(banner.getTone()).isEqualTo(Tone.WARNING);
            assertThat(banner.getText()).isEqualTo("The records are two hours old");
        });
        assertThat(root.getChildren().get(5)).isInstanceOfSatisfying(ToggleSwitch.class,
                toggle -> assertThat(toggle.isSelected()).isTrue());
        assertThat(root.getChildren().get(6)).isInstanceOfSatisfying(SegmentedButton.class,
                segmented -> assertThat(segmented.getButtons()).extracting(ToggleButton::getText)
                        .containsExactly("List", "Grid"));
        assertThat(root.getChildren().get(7)).isInstanceOfSatisfying(EmptyState.class,
                empty -> assertThat(empty.getTitle()).isEqualTo("No record selected"));
    }
}
