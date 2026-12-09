package org.delcom.ifs25059springbootcompetia.controller;

import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.domain.port.FileStorage;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** Image upload for signed-in users; files are served back from /uploads/**. */
@RestController
@RequestMapping("/api/files")
public class FileController {
    static final long MAX_BYTES = 5L * 1024 * 1024;
    private final FileStorage storage;

    public FileController(FileStorage storage) { this.storage = storage; }

    @PostMapping
    public ResponseEntity<?> upload(@RequestParam("file") MultipartFile file, HttpSession session) {
        if (AuthSession.accountId(session) == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Silakan masuk terlebih dahulu."));
        }
        if (file.isEmpty() || file.getSize() > MAX_BYTES) {
            return ResponseEntity.badRequest().body(Map.of("message", "File wajib diisi dan maksimal berukuran 5 MB."));
        }
        // Unsupported content types raise DomainException -> 400 via ApiExceptionHandler.
        try (InputStream input = file.getInputStream()) {
            String storedPath = storage.store(input, file.getOriginalFilename(), file.getContentType());
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("path", storedPath));
        } catch (IOException exception) {
            return ResponseEntity.badRequest().body(Map.of("message", "File tidak dapat dibaca."));
        }
    }
}
