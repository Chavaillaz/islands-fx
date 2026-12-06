package com.chavaillaz.javafx.islands.text;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.ListResourceBundle;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.chavaillaz.javafx.islands.internal.Texts;
import com.chavaillaz.javafx.islands.theme.ThemeMode;

@DisplayName("Translations")
class TranslationsTest {

    private static final Locale SWISS_ITALIAN = Locale.of("it", "CH");

    private final Locale formerDisplay = Locale.getDefault(Locale.Category.DISPLAY);

    @AfterEach
    void restore() {
        Locale.setDefault(Locale.Category.DISPLAY, formerDisplay);
        Translations.remove(Locale.ITALIAN);
        Translations.remove(SWISS_ITALIAN);
        Translations.remove(Locale.FRENCH);
    }

    private static ResourceBundle texts(String... keysAndTexts) {
        Object[][] contents = new Object[keysAndTexts.length / 2][];
        for (int index = 0; index < contents.length; index++) {
            contents[index] = new Object[] {keysAndTexts[2 * index], keysAndTexts[2 * index + 1]};
        }
        return new ListResourceBundle() {

            @Override
            protected Object[][] getContents() {
                return contents;
            }
        };
    }

    @Test
    @DisplayName("Shows the texts added for a language, the library's for those they lack")
    void showsTextsAdded() {
        Translations.add(Locale.ITALIAN, texts(
                "theme.light", "Chiaro",
                "toolWindow.toggle", "Mostra o nasconde la finestra degli strumenti {0}"));
        Locale.setDefault(Locale.Category.DISPLAY, Locale.ITALIAN);

        assertThat(ThemeMode.LIGHT.displayName()).isEqualTo("Chiaro");
        assertThat(ThemeMode.DARK.displayName()).isEqualTo("Dark");
        assertThat(Texts.format("toolWindow.toggle", "Ordini"))
                .isEqualTo("Mostra o nasconde la finestra degli strumenti Ordini");
    }

    @Test
    @DisplayName("Applies the texts of a language to its countries, unless one has texts of its own")
    void appliesTextsOfLanguageToCountries() {
        Translations.add(Locale.ITALIAN, texts("theme.light", "Chiaro", "theme.dark", "Scuro"));

        assertThat(Translations.get("theme.light", SWISS_ITALIAN)).isEqualTo("Chiaro");

        Translations.add(SWISS_ITALIAN, texts("theme.light", "Chiaro (CH)"));
        assertThat(Translations.get("theme.light", SWISS_ITALIAN)).isEqualTo("Chiaro (CH)");
        assertThat(Translations.get("theme.dark", SWISS_ITALIAN)).isEqualTo("Scuro");
        assertThat(Translations.get("theme.light", Locale.ITALY)).isEqualTo("Chiaro");
    }

    @Test
    @DisplayName("Changes some texts of a language the library speaks, until removed")
    void changesTextsOfLanguageSpoken() {
        Translations.add(Locale.FRENCH, texts("toolWindow.hide", "Cacher"));

        assertThat(Translations.get("toolWindow.hide", Locale.FRENCH)).isEqualTo("Cacher");
        assertThat(Translations.get("theme.dark", Locale.FRENCH)).isEqualTo("Sombre");

        Translations.remove(Locale.FRENCH);
        assertThat(Translations.get("toolWindow.hide", Locale.FRENCH)).isEqualTo("Masquer");
    }

    @Test
    @DisplayName("Refuses a text that is not the pattern its key needs, keeping the texts added before")
    void refusesTextNotPattern() {
        Translations.add(Locale.ITALIAN, texts("tasks.running", "{0} attività in corso"));

        assertThatIllegalArgumentException()
                .isThrownBy(() -> Translations.add(Locale.ITALIAN, texts("tasks.running", "{0} attività in corso {")))
                .withMessageContaining("tasks.running");
        assertThat(Translations.get("tasks.running", Locale.ITALIAN)).isEqualTo("{0} attività in corso");
    }

    @Test
    @DisplayName("Logs the keys the library does not have, and takes braces in a text without placeholders")
    void takesUnknownKeys() {
        Translations.add(Locale.ITALIAN, texts("theme.ligth", "Chiaro", "tabs.discard", "Non salvare {"));

        assertThat(Translations.get("theme.light", Locale.ITALIAN)).isEqualTo("Light");
        assertThat(Translations.get("tabs.discard", Locale.ITALIAN)).isEqualTo("Non salvare {");
    }

    @Test
    @DisplayName("Gives the keys of the texts the library shows")
    void givesKeys() {
        assertThat(Translations.keys()).contains("theme.light", "toolWindow.toggle", "breadcrumbs.hidden");
        assertThat(Translations.keys())
                .allSatisfy(key -> assertThat(Translations.get(key, Locale.ENGLISH)).isNotBlank());
        assertThatExceptionOfType(MissingResourceException.class)
                .isThrownBy(() -> Translations.get("unknown", Locale.ENGLISH));
    }
}
