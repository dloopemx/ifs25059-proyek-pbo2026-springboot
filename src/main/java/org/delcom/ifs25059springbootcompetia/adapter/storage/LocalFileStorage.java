package org.delcom.ifs25059springbootcompetia.adapter.storage;

import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.domain.port.FileStorage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Component
public class LocalFileStorage implements FileStorage {
    private static final Map<String, String> EXTENSIONS = Map.of(
            "image/jpeg", ".jpg", "image/png", ".png", "image/webp", ".webp", "image/gif", ".gif");
    private final Path uploadDirectory;
    public LocalFileStorage(@Value("${app.upload-dir:./uploads}") String uploadDirectory) {
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }
    @Override public String store(InputStream input, String originalFilename, String contentType) {
        String extension = EXTENSIONS.get(contentType == null ? "" : contentType.toLowerCase(Locale.ROOT));
        if (extension == null) throw new DomainException("Hanya file gambar JPG, PNG, WEBP, atau GIF yang diizinkan.");
        String name = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(uploadDirectory);
            // The file name is a server-generated UUID, so the target always stays inside uploadDirectory.
            Files.copy(input, uploadDirectory.resolve(name));
            return "/uploads/" + name;
        } catch (IOException exception) {
            throw new DomainException("File gagal disimpan.", exception);
        }
    }
    public Path getUploadDirectory() { return uploadDirectory; }
}
