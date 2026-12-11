package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Vaadin entry point that hosts the React client (iframe). A visible heading is rendered in the main
 * document first, so the page has real content of its own (needed by Lighthouse/first paint), and is
 * hidden once the embedded application has loaded.
 */
@Route("")
@StyleSheet(ViewSupport.STYLESHEET)
@PageTitle("COMPETIA — AI Competition Recommendation System")
public class CompetiaHomeView extends Div {
    public CompetiaHomeView() {
        setSizeFull();
        addClassName("home-root");
        H1 title = new H1("COMPETIA");
        Paragraph subtitle = new Paragraph("Rekomendasi kompetisi berbasis AI dan Team Finder untuk mahasiswa. Memuat aplikasi…");
        Div intro = new Div(title, subtitle);
        intro.setId("home-intro");
        intro.addClassName("home-intro");

        IFrame app = new IFrame("/app/index.html");
        app.setWidth("100%");
        app.setHeight("100%");
        app.addClassName("home-frame");
        app.getElement().setAttribute("title", "COMPETIA application");
        app.getElement().setAttribute("loading", "eager");
        // Hide the intro when the React client is ready (also if it loaded before this script ran).
        app.getElement().executeJs("const frame = this; const hide = () => { $0.style.display = 'none'; };"
                + " frame.addEventListener('load', hide);"
                + " try { if (frame.contentDocument && frame.contentDocument.readyState === 'complete'"
                + " && frame.contentDocument.body && frame.contentDocument.body.childElementCount > 0) { hide(); } } catch (e) { hide(); }"
                + " setTimeout(hide, 8000);", intro.getElement());
        add(intro, app);
    }
}
