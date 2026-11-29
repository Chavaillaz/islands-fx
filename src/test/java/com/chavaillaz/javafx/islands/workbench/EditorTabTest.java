package com.chavaillaz.javafx.islands.workbench;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.function.BooleanSupplier;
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

    @Test
    @DisplayName("Keeps the saver it is given, none unless told otherwise")
    void keepsSaver() {
        EditorTab tab = new EditorTab();
        BooleanSupplier saver = () -> true;
        assertThat(tab.getSaver()).isNull();

        tab.saverProperty().set(saver);
        assertThat(tab.getSaver()).isSameAs(saver);
        tab.setSaver(null);
        assertThat(tab.getSaver()).isNull();
        assertThat(new EditorTab("SO-10042").getText()).isEqualTo("SO-10042");
    }
}
