package com.chavaillaz.javafx.islands.control;

import static org.assertj.core.api.Assertions.assertThat;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import com.chavaillaz.javafx.islands.JavaFxExtension;
import com.chavaillaz.javafx.islands.action.Action;
import com.chavaillaz.javafx.islands.icon.IconView;
import com.chavaillaz.javafx.islands.icon.Icons;

@ExtendWith(JavaFxExtension.class)
@DisplayName("Banner")
class BannerTest {

    private final Banner banner = new Banner(Tone.WARNING, "The records are two hours old");

    private Banner skinned() {
        new Scene(new StackPane(banner));
        banner.applyCss();
        return banner;
    }

    @Test
    @DisplayName("Tells its text after the icon of its tone, in the colors of its tone")
    void tellsTextAfterIcon() {
        skinned();

        assertThat(banner.getStyleClass()).contains("banner");
        assertThat(banner.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("warning"));
        assertThat(((IconView) banner.lookup(".banner-icon")).getIcon()).isEqualTo(Icons.WARNING);
        assertThat(((Label) banner.lookup(".banner-text")).getText()).isEqualTo("The records are two hours old");
        assertThat(banner.isFocusTraversable()).isFalse();

        banner.setTone(Tone.DANGER);
        assertThat(banner.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("danger"))
                .doesNotContain(PseudoClass.getPseudoClass("warning"));
        assertThat(((IconView) banner.lookup(".banner-icon")).getIcon()).isEqualTo(Icons.ERROR);
    }

    @Test
    @DisplayName("Informs unless told otherwise, or while its tone is missing")
    void informsUnlessTold() {
        Banner informing = new Banner();
        assertThat(informing.getTone()).isEqualTo(Tone.INFO);
        assertThat(informing.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("info"));

        banner.setTone(null);
        assertThat(banner.getTone()).isEqualTo(Tone.INFO);
        assertThat(banner.getPseudoClassStates()).contains(PseudoClass.getPseudoClass("info"));
        banner.textProperty().set(null);
        assertThat(banner.getText()).isEmpty();
    }

    @Test
    @DisplayName("Links to its actions, and hides once closed, taking no room")
    void linksToActionsAndCloses() {
        SimpleBooleanProperty refreshed = new SimpleBooleanProperty();
        banner.getActions().add(Action.builder("test.refresh", "Refresh").handler(() -> refreshed.set(true)).build());
        skinned();
        ButtonBase close = (ButtonBase) banner.lookup(".banner-close");
        assertThat(close.isManaged()).isFalse();

        Hyperlink link = (Hyperlink) banner.lookup(".banner-action");
        assertThat(link.getText()).isEqualTo("Refresh");
        link.fire();
        assertThat(refreshed.get()).isTrue();

        banner.setClosable(true);
        assertThat(banner.isClosable()).isTrue();
        assertThat(close.isVisible()).isTrue();
        close.fire();
        assertThat(banner.isVisible()).isFalse();
        assertThat(banner.isManaged()).isFalse();
    }

    @Test
    @DisplayName("Gives each tone its icon")
    void givesEachToneItsIcon() {
        assertThat(Tone.NEUTRAL.icon()).isEqualTo(Icons.INFO);
        assertThat(Tone.INFO.icon()).isEqualTo(Icons.INFO);
        assertThat(Tone.SUCCESS.icon()).isEqualTo(Icons.SUCCESS);
        assertThat(Tone.WARNING.icon()).isEqualTo(Icons.WARNING);
        assertThat(Tone.DANGER.icon()).isEqualTo(Icons.ERROR);
    }

    @Test
    @DisplayName("Leaves nothing of its skin behind once given another one")
    void replacesItsSkin() {
        skinned();
        banner.setSkin(new BannerSkin(banner));

        assertThat(banner.lookupAll(".banner-text")).hasSize(1);
    }
}
