package com.chavaillaz.javafx.islands.theme;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.chavaillaz.javafx.islands.control.Tone;

@DisplayName("Styling reference")
class StylingReferenceTest {

    private static final Path REFERENCE = Path.of("docs", "css-reference.md");
    private static final Path SOURCES = Path.of("src", "main", "java");
    private static final Pattern COLOR = Pattern.compile("^\\s*(-[a-z0-9-]+):", Pattern.MULTILINE);
    private static final Pattern STYLE_CLASSES =
            Pattern.compile("getStyleClass\\(\\)\\.(?:add|addAll|setAll)\\(([^;]*)\\);");
    private static final Pattern LITERAL = Pattern.compile("\"([a-z][a-z0-9-]*[a-z0-9])\"");
    private static final Pattern PSEUDO_CLASS = Pattern.compile("PseudoClass\\.getPseudoClass\\(\"([a-z-]+)\"\\)");

    @Test
    @DisplayName("Names every color the themes define")
    void namesEveryColor() throws IOException {
        String reference = Files.readString(REFERENCE);
        Set<String> colors = new TreeSet<>();
        try (InputStream theme = Theme.class.getResourceAsStream("light.css")) {
            Matcher matcher = COLOR.matcher(new String(theme.readAllBytes(), UTF_8));
            while (matcher.find()) {
                colors.add(matcher.group(1));
            }
        }

        assertThat(colors).hasSizeGreaterThan(40)
                .allSatisfy(color -> assertThat(reference).contains("`" + color + "`"));
    }

    @Test
    @DisplayName("Names every style class and pseudo-class the library gives its nodes")
    void namesEveryStyleClass() throws IOException {
        String reference = Files.readString(REFERENCE);
        Set<String> names = new TreeSet<>();
        try (Stream<Path> sources = Files.walk(SOURCES)) {
            for (Path source : sources.filter(path -> path.toString().endsWith(".java")).toList()) {
                String code = Files.readString(source);
                Matcher calls = STYLE_CLASSES.matcher(code);
                while (calls.find()) {
                    Matcher literals = LITERAL.matcher(calls.group(1));
                    while (literals.find()) {
                        names.add("." + literals.group(1));
                    }
                }
                Matcher pseudoClasses = PSEUDO_CLASS.matcher(code);
                while (pseudoClasses.find()) {
                    names.add(":" + pseudoClasses.group(1));
                }
            }
        }
        for (Tone tone : Tone.values()) {
            names.add(":" + tone.name().toLowerCase(Locale.ROOT));
        }

        assertThat(names).hasSizeGreaterThan(60)
                .allSatisfy(name -> assertThat(reference).contains("`" + name + "`"));
    }
}
