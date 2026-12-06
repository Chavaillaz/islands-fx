package com.chavaillaz.javafx.islands.internal;

import static java.util.Objects.requireNonNull;

import java.lang.System.Logger.Level;
import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Gives the texts the library shows, in the language of the user: those an application added for it first, then
 * the library's own in English, French or German, after the locale of the display, English otherwise.
 * <p>
 * A text is looked up each time a control is made, so that a locale changed before is followed.
 */
public final class Texts {

    private static final System.Logger LOGGER = System.getLogger(Texts.class.getName());

    private static final String BUNDLE = "com.chavaillaz.javafx.islands.internal.messages";

    private static final Map<Locale, ResourceBundle> ADDED = new ConcurrentHashMap<>();

    private Texts() {
    }

    /**
     * Gives a text in the language of the user.
     *
     * @param key the key of the text
     * @return the text
     */
    public static String get(String key) {
        return get(key, locale());
    }

    /**
     * Gives a text in a language: the one added for the locale, or else for its language, or else the library's.
     *
     * @param key    the key of the text
     * @param locale the locale
     * @return the text
     * @throws java.util.MissingResourceException when the library has no text of that key
     */
    public static String get(String key, Locale locale) {
        for (Locale each : List.of(locale, Locale.of(locale.getLanguage()))) {
            ResourceBundle added = ADDED.get(each);
            if (added != null && added.containsKey(key)) {
                return added.getString(key);
            }
        }
        return bundle(locale).getString(key);
    }

    /**
     * Gives a text in the language of the user, its placeholders, such as {@code {0}}, replaced by the given values.
     *
     * @param key    the key of the text
     * @param values the values of the placeholders, in their order
     * @return the text
     */
    public static String format(String key, Object... values) {
        Locale locale = locale();
        return new MessageFormat(get(key, locale), locale).format(values);
    }

    /**
     * Gives the keys of the texts the library shows.
     *
     * @return the keys
     */
    public static Set<String> keys() {
        return Set.copyOf(ResourceBundle.getBundle(BUNDLE, Locale.ROOT).keySet());
    }

    /**
     * Adds the texts of a locale, replacing those added for it before. A key the library does not have, such as one
     * misspelled, is logged as a warning.
     *
     * @param locale the locale
     * @param texts  the texts, by their key
     * @throws IllegalArgumentException when a text replacing one with placeholders is not a valid pattern
     */
    public static void add(Locale locale, ResourceBundle texts) {
        requireNonNull(locale, "locale");
        ResourceBundle library = ResourceBundle.getBundle(BUNDLE, Locale.ROOT);
        Set<String> unknown = new TreeSet<>();
        for (String key : requireNonNull(texts, "texts").keySet()) {
            if (!library.containsKey(key)) {
                unknown.add(key);
            } else if (library.getString(key).contains("{")) {
                checkPattern(key, texts.getString(key), locale);
            }
        }
        if (!unknown.isEmpty()) {
            LOGGER.log(Level.WARNING, "The texts added for {0} have keys unknown to the library: {1}", locale, unknown);
        }
        ADDED.put(locale, texts);
    }

    /**
     * Removes the texts added for a locale.
     *
     * @param locale the locale
     */
    public static void remove(Locale locale) {
        ADDED.remove(requireNonNull(locale, "locale"));
    }

    /**
     * Gives the texts of the library in the language of a locale, or the English ones: rather than those of the
     * default locale, which the lookup falls back to for a language the library does not speak.
     */
    private static ResourceBundle bundle(Locale locale) {
        ResourceBundle bundle = ResourceBundle.getBundle(BUNDLE, locale);
        return bundle.getLocale().getLanguage().equals(locale.getLanguage())
                ? bundle
                : ResourceBundle.getBundle(BUNDLE, Locale.ROOT);
    }

    private static void checkPattern(String key, String text, Locale locale) {
        try {
            new MessageFormat(text, locale);
        } catch (IllegalArgumentException failure) {
            throw new IllegalArgumentException("The text " + key + " added for " + locale + " is not a pattern: "
                    + failure.getMessage(), failure);
        }
    }

    private static Locale locale() {
        return Locale.getDefault(Locale.Category.DISPLAY);
    }
}
