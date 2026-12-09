package org.delcom.ifs25059springbootcompetia.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Minimal .env loader; OS environment variables always take precedence. */
public final class DotEnv {
    private DotEnv() { }

    /** Loads ./.env (or the file named by -Ddotenv.path) into system properties. */
    public static void load() {
        load(Path.of(System.getProperty("dotenv.path", ".env")));
    }

    public static void load(Path file) {
        if (!Files.isRegularFile(file)) return;
        try {
            for (String raw : Files.readAllLines(file)) {
                String line = raw.trim();
                int split = line.indexOf('=');
                if (line.startsWith("#") || split <= 0) continue;
                String key = line.substring(0, split).trim();
                String value = unquote(line.substring(split + 1).trim());
                if (System.getenv(key) == null) System.setProperty(key, value);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Tidak dapat membaca file .env", exception);
        }
    }

    static String unquote(String value) {
        boolean doubleQuoted = value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"");
        boolean singleQuoted = value.length() >= 2 && value.startsWith("'") && value.endsWith("'");
        return doubleQuoted || singleQuoted ? value.substring(1, value.length() - 1) : value;
    }
}
