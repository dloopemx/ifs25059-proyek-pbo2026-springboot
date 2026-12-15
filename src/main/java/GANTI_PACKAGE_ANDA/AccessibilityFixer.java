// GANTI baris package di bawah sesuai package aplikasi Anda
// (harus sama atau berada di bawah package class @SpringBootApplication).
package com.example.app;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Perbaikan aksesibilitas global (Axe): title, landmark main/banner/navigation,
 * heading level-1, dan region. Tidak mengubah view yang sudah ada.
 */
@Component
public class AccessibilityFixer implements VaadinServiceInitListener {

    private static final String APP_NAME = "COMPETIA";
    private static final String SCRIPT = loadScript();

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> {
            UI ui = uiEvent.getUI();
            ui.getPage().executeJs(SCRIPT);

            ui.addAfterNavigationListener(nav -> {
                String title = ui.getInternals().getTitle();
                if (title == null || title.isBlank()) {
                    ui.getPage().setTitle(titleFor(nav.getLocation().getPath()));
                }
            });
        });
    }

    private static String titleFor(String path) {
        String p = path == null ? "" : path.replaceAll("^/+|/+$", "");
        String name = switch (p) {
            case "", "dashboard" -> "Dashboard";
            case "login" -> "Masuk";
            case "register" -> "Daftar";
            case "profile" -> "Profil Saya";
            case "users" -> "Pengguna";
            default -> Character.toUpperCase(p.charAt(0)) + p.substring(1);
        };
        return name + " | " + APP_NAME;
    }

    private static String loadScript() {
        try (InputStream in = AccessibilityFixer.class.getResourceAsStream("/a11y-fix.js")) {
            if (in == null) {
                throw new IllegalStateException("a11y-fix.js tidak ditemukan di src/main/resources");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
