package com.chavaillaz.javafx.islands.text;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import com.chavaillaz.javafx.islands.internal.Texts;

/**
 * The texts the library shows, such as its menus and the tooltips of its buttons, in the language of the display
 * ({@code Locale.Category.DISPLAY}). The library speaks English, French and German, and English for any other
 * language: an application adds the texts of another language, or changes some of those the library has.
 * <p>
 * The texts added for a locale are shown for that locale, and for any locale of its language that has none of its
 * own, such as Italian texts for Swiss Italian. A text they lack is the library's. A text holding placeholders, such
 * as {@code {0}}, is a pattern of {@link java.text.MessageFormat}, in which an apostrophe is written twice. A text is
 * read when the control showing it is made: the application adds its texts before building its windows.
 * <p>
 * It can be used from any thread.
 */
public final class Translations {

    private Translations() {
    }

    /**
     * Adds the texts of a locale, replacing those added for it before, such as from the properties file of the
     * application: {@code ResourceBundle.getBundle("app.islands", Locale.ITALIAN)}. A key the library does not have,
     * such as one misspelled, is logged as a warning.
     *
     * @param locale the locale, such as {@link Locale#ITALIAN} for every Italian locale
     * @param texts  the texts, by the keys of the library ({@link #keys()})
     * @throws IllegalArgumentException when a text replacing one with placeholders is not a valid pattern, the texts
     *                                  added before being kept
     */
    public static void add(Locale locale, ResourceBundle texts) {
        Texts.add(locale, texts);
    }

    /**
     * Removes the texts added for a locale, the library showing its own again.
     *
     * @param locale the locale, as the texts were added for
     */
    public static void remove(Locale locale) {
        Texts.remove(locale);
    }

    /**
     * Gives the keys of the texts the library shows, which the texts added are given by.
     *
     * @return the keys, such as {@code theme.dark}
     */
    public static Set<String> keys() {
        return Texts.keys();
    }

    /**
     * Gives the text the library shows for a key in a locale, such as the English one for a translator.
     *
     * @param key    the key of the text
     * @param locale the locale
     * @return the text, added by the application or else the library's
     * @throws java.util.MissingResourceException when the library has no text of that key
     */
    public static String get(String key, Locale locale) {
        return Texts.get(key, locale);
    }
}
