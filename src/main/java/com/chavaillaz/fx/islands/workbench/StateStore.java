package com.chavaillaz.fx.islands.workbench;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Where the {@link WindowState state of the window} is kept from one run to the next, as text values: in the
 * preferences of the user ({@link #of(Preferences)}), in a file ({@link #of(Path)}), or anywhere else an application
 * implements.
 */
public interface StateStore {

    /** The name of the child node of preferences the state is kept in. */
    String PREFERENCES_NODE = "workbench";

    /**
     * Reads the values kept.
     *
     * @return the values, by their key, empty when none was kept
     * @throws IOException when the values cannot be read
     */
    Map<String, String> read() throws IOException;

    /**
     * Replaces the values kept.
     *
     * @param values the values, by their key
     * @throws IOException when the values cannot be written
     */
    void write(Map<String, String> values) throws IOException;

    /**
     * Keeps the values in the child node {@value #PREFERENCES_NODE} of a node of preferences, which the store replaces
     * at each write, the other values of the node being left alone. A key or a value longer than preferences hold
     * ({@link Preferences#MAX_KEY_LENGTH}, {@link Preferences#MAX_VALUE_LENGTH}), or holding a character they refuse,
     * such as the null character, is left out.
     *
     * @param preferences the node, such as {@code Preferences.userNodeForPackage(App.class)}
     * @return the store
     */
    static StateStore of(Preferences preferences) {
        Preferences node = preferences.node(PREFERENCES_NODE);
        return new StateStore() {

            @Override
            public Map<String, String> read() throws IOException {
                try {
                    Map<String, String> values = new LinkedHashMap<>();
                    for (String key : node.keys()) {
                        String value = node.get(key, null);
                        if (value != null) {
                            values.put(key, value);
                        }
                    }
                    return values;
                } catch (BackingStoreException | IllegalStateException failure) {
                    throw new IOException("Could not read the preferences " + node.absolutePath(), failure);
                }
            }

            @Override
            public void write(Map<String, String> values) throws IOException {
                try {
                    node.clear();
                    values.forEach((key, value) -> {
                        if (key.length() <= Preferences.MAX_KEY_LENGTH
                                && value.length() <= Preferences.MAX_VALUE_LENGTH) {
                            try {
                                node.put(key, value);
                            } catch (IllegalArgumentException refused) {
                                // Left out, such as a value holding a character the preferences refuse
                            }
                        }
                    });
                    node.flush();
                } catch (BackingStoreException | IllegalStateException failure) {
                    throw new IOException("Could not write the preferences " + node.absolutePath(), failure);
                }
            }
        };
    }

    /**
     * Keeps the values in a file of properties, written in UTF-8, which the store replaces as a whole at each write,
     * so that a run stopped while writing leaves the former one where the file system moves files at once. A file that
     * holds no properties, such as one damaged, cannot be read.
     *
     * @param file the file, such as one in the folder of the settings of the application
     * @return the store
     */
    static StateStore of(Path file) {
        return new StateStore() {

            @Override
            public Map<String, String> read() throws IOException {
                if (!Files.exists(file)) {
                    return Map.of();
                }
                Properties properties = new Properties();
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    properties.load(reader);
                } catch (IllegalArgumentException damaged) {
                    throw new IOException("The file " + file + " holds no properties", damaged);
                }
                Map<String, String> values = new LinkedHashMap<>();
                properties.stringPropertyNames().forEach(key -> values.put(key, properties.getProperty(key)));
                return values;
            }

            @Override
            public void write(Map<String, String> values) throws IOException {
                Properties properties = new Properties();
                properties.putAll(values);
                Path folder = file.toAbsolutePath().getParent();
                if (folder != null) {
                    Files.createDirectories(folder);
                }
                Path written = Files.createTempFile(folder, file.getFileName().toString(), ".tmp");
                try {
                    try (Writer writer = Files.newBufferedWriter(written, StandardCharsets.UTF_8)) {
                        properties.store(writer, "The state of the main window");
                    }
                    try {
                        Files.move(written, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                    } catch (AtomicMoveNotSupportedException unsupported) {
                        Files.move(written, file, StandardCopyOption.REPLACE_EXISTING);
                    }
                } finally {
                    Files.deleteIfExists(written);
                }
            }
        };
    }
}
