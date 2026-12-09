package org.delcom.ifs25059springbootcompetia.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DotEnvTest {
    private static final List<String> KEYS = List.of("DOTENV_PLAIN", "DOTENV_DOUBLE", "DOTENV_SINGLE", "DOTENV_EMPTY", "DOTENV_EQ");

    @AfterEach void cleanUp() {
        KEYS.forEach(System::clearProperty);
        System.clearProperty("dotenv.path");
    }

    @Test void loadsKeyValuePairsAndSkipsCommentsAndInvalidLines() throws IOException {
        Path file = Files.createTempFile("competia", ".env");
        Files.writeString(file, String.join("\n",
                "# komentar",
                "",
                "TANPA_SAMA_DENGAN",
                "=tanpa-kunci",
                "DOTENV_PLAIN = nilai biasa ",
                "DOTENV_DOUBLE=\"dengan kutip\"",
                "DOTENV_SINGLE='kutip tunggal'",
                "DOTENV_EMPTY=",
                "DOTENV_EQ=a=b",
                "PATH=jangan-ditimpa"));
        DotEnv.load(file);
        assertEquals("nilai biasa", System.getProperty("DOTENV_PLAIN"));
        assertEquals("dengan kutip", System.getProperty("DOTENV_DOUBLE"));
        assertEquals("kutip tunggal", System.getProperty("DOTENV_SINGLE"));
        assertEquals("", System.getProperty("DOTENV_EMPTY"));
        assertEquals("a=b", System.getProperty("DOTENV_EQ"));
        assertNotEquals("jangan-ditimpa", System.getProperty("PATH"));
    }

    @Test void unquoteOnlyRemovesMatchingQuotes() {
        assertEquals("", DotEnv.unquote(""));
        assertEquals("\"", DotEnv.unquote("\""));
        assertEquals("\"setengah", DotEnv.unquote("\"setengah"));
        assertEquals("'setengah", DotEnv.unquote("'setengah"));
        assertEquals("ok", DotEnv.unquote("'ok'"));
        assertEquals("ok", DotEnv.unquote("\"ok\""));
        assertEquals("ok", DotEnv.unquote("ok"));
    }

    @Test void missingFileIsIgnoredAndUnreadableFileFails() throws IOException {
        System.setProperty("dotenv.path", Files.createTempDirectory("competia-none").resolve(".env").toString());
        assertDoesNotThrow(() -> { DotEnv.load(); });
        Path binary = Files.createTempFile("competia-bad", ".env");
        Files.write(binary, new byte[] {(byte) 0xC3, (byte) 0x28, (byte) 0xFF});
        assertThrows(IllegalStateException.class, () -> DotEnv.load(binary));
        assertEquals(3, Files.readAllBytes(binary).length);
        assertTrue(new String(Files.readAllBytes(binary), StandardCharsets.ISO_8859_1).length() > 0);
    }
}
