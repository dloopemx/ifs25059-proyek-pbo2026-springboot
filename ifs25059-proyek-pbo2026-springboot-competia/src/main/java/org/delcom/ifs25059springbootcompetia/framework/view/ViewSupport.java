package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.NativeLabel;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.server.VaadinServletRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;

import java.util.Optional;

/** Shared helpers for the Vaadin auth pages: current session/account and a simple card layout. */
final class ViewSupport {
    private ViewSupport() { }

    static HttpServletRequest currentRequest() {
        VaadinServletRequest request = VaadinServletRequest.getCurrent();
        return request == null ? null : request.getHttpServletRequest();
    }

    static HttpSession currentSession() {
        HttpServletRequest request = currentRequest();
        return request == null ? null : request.getSession(false);
    }

    static Optional<StudentAccount> currentAccount(StudentAuthUseCase auth) {
        Long id = AuthSession.accountId(currentSession());
        return id == null ? Optional.empty() : auth.findById(id);
    }

    /** Native &lt;input&gt; with a stable id, so automated testers can find it. */
    static Input input(String id, String type, String placeholder) {
        Input input = new Input();
        input.setId(id);
        input.setType(type);
        input.setPlaceholder(placeholder);
        input.getElement().setAttribute("name", id);
        // Sync every keystroke so Enter / automated form fills never submit a stale value.
        input.setValueChangeMode(ValueChangeMode.EAGER);
        input.getStyle().set("width", "100%").set("box-sizing", "border-box").set("padding", "12px 14px")
                .set("border", "1px solid #334155").set("border-radius", "12px").set("background", "#0f172a")
                .set("color", "#f8fafc").set("font-size", "15px").set("margin", "6px 0 14px");
        return input;
    }

    static NativeLabel label(String text, Input forInput) {
        NativeLabel label = new NativeLabel(text);
        label.setFor(forInput);
        label.getStyle().set("font-size", "13px").set("font-weight", "600").set("color", "#cbd5e1");
        return label;
    }

    static NativeButton primaryButton(String id, String text) {
        NativeButton button = new NativeButton(text);
        button.setId(id);
        button.getElement().setAttribute("type", "submit");
        button.getStyle().set("width", "100%").set("padding", "12px").set("border", "0").set("border-radius", "12px")
                .set("background", "linear-gradient(90deg,#0ea5e9,#2563eb)").set("color", "white")
                .set("font-weight", "700").set("font-size", "15px").set("cursor", "pointer").set("margin-top", "4px");
        return button;
    }

    static Paragraph errorText() {
        Paragraph error = new Paragraph();
        error.setId("form-error");
        error.getElement().setAttribute("role", "alert");
        error.getStyle().set("color", "#fda4af").set("font-size", "14px").set("min-height", "20px").set("margin", "0 0 8px");
        return error;
    }

    static Anchor link(String href, String text) {
        Anchor anchor = new Anchor(href, text);
        anchor.getStyle().set("color", "#38bdf8").set("font-weight", "600");
        return anchor;
    }

    /** Full-page dark background with a centred card. */
    static Div page(String title, String subtitle, Component... content) {
        Div card = new Div();
        card.getStyle().set("width", "100%").set("max-width", "420px").set("background", "#111c2e")
                .set("border", "1px solid rgba(255,255,255,.1)").set("border-radius", "24px").set("padding", "32px")
                .set("box-shadow", "0 20px 60px rgba(0,0,0,.4)").set("color", "#e2e8f0");
        H1 heading = new H1(title);
        heading.getStyle().set("font-size", "26px").set("margin", "0 0 6px").set("color", "white");
        Paragraph sub = new Paragraph(subtitle);
        sub.getStyle().set("margin", "0 0 22px").set("color", "#94a3b8").set("font-size", "14px");
        card.add(heading, sub);
        card.add(content);
        Div page = new Div(card);
        page.setSizeFull();
        page.getStyle().set("min-height", "100vh").set("display", "flex").set("align-items", "center")
                .set("justify-content", "center").set("padding", "24px").set("box-sizing", "border-box")
                .set("background", "radial-gradient(circle at top,#12304f,#0b1220 60%)")
                .set("font-family", "Inter, 'Segoe UI', system-ui, sans-serif");
        return page;
    }
}
