package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import javafx.scene.control.Label;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;

@ExtendWith(JavaFxExtension.class)
@DisplayName("EditorTab")
class EditorTabTest {

    @Test
    @DisplayName("Carries the style classes of its state, pinned and holding changes not saved, as it changes")
    void carriesStyleClassesOfState() {
        EditorTab tab = new EditorTab("SO-10042", new Label("Ada Lovelace"));
        assertThat(tab.getStyleClass()).containsExactly("tab");
        assertThat(tab.isPinned()).isFalse();
        assertThat(tab.isModified()).isFalse();

        tab.setPinned(true);
        tab.setModified(true);
        assertThat(tab.getStyleClass()).containsExactly("tab", "pinned", "modified");
        tab.setPinned(false);
        tab.setModified(false);
        assertThat(tab.getStyleClass()).containsExactly("tab");
    }
}
