package org.delcom.ifs25059springbootcompetia.adapter.storage;

import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LocalFileStorageTest {
    private Path root;

    @BeforeEach void setUp() throws IOException { root = Files.createTempDirectory("competia-uploads"); }

    @Test void storesSupportedImagesUnderGeneratedNames() throws IOException {
        LocalFileStorage storage = new LocalFileStorage(root.resolve("uploads").toString());
        String path = storage.store(new ByteArrayInputStream(new byte[] {1, 2, 3}), "../../evil.png", "IMAGE/PNG");
        assertTrue(path.matches("^/uploads/[0-9a-f-]{36}\\.png$"));
        Path stored = storage.getUploadDirectory().resolve(path.substring("/uploads/".length()));
        assertTrue(java.util.Arrays.equals(new byte[] {1, 2, 3}, Files.readAllBytes(stored)));
        assertTrue(storage.store(new ByteArrayInputStream(new byte[] {4}), "a.jpg", "image/jpeg").endsWith(".jpg"));
    }

    @Test void rejectsUnsupportedOrMissingContentType() {
        LocalFileStorage storage = new LocalFileStorage(root.toString());
        assertThrows(DomainException.class, () -> storage.store(new ByteArrayInputStream(new byte[0]), "a.exe", "application/octet-stream"));
        assertThrows(DomainException.class, () -> storage.store(new ByteArrayInputStream(new byte[0]), "a", null));
    }

    @Test void reportsIoFailures() throws IOException {
        Path notADirectory = Files.createFile(root.resolve("file.txt"));
        LocalFileStorage storage = new LocalFileStorage(notADirectory.toString());
        DomainException error = assertThrows(DomainException.class,
                () -> storage.store(new ByteArrayInputStream(new byte[] {1}), "a.gif", "image/gif"));
        assertNotNull(error.getCause());
    }

}
