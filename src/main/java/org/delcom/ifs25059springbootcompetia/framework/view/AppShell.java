package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Inline;
import com.vaadin.flow.server.AppShellSettings;
import com.vaadin.flow.theme.aura.Aura;

/** Page-level settings for every Vaadin page: theme, language and SEO metadata. */
@StyleSheet(Aura.STYLESHEET)
public class AppShell implements AppShellConfigurator {
    @Override
    public void configurePage(AppShellSettings settings) {
        settings.addMetaTag("description",
                "COMPETIA membantu mahasiswa menemukan kompetisi yang cocok dengan rekomendasi AI dan membentuk tim lomba.");
        settings.addInlineWithContents(Inline.Position.PREPEND, "document.documentElement.lang='id';",
                Inline.Wrapping.JAVASCRIPT);
    }
}
