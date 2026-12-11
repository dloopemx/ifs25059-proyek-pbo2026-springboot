package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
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

/**
 * Shared helpers for the Vaadin auth pages: current session/account and a simple card layout.
 * Visual styling lives in static/css/competia-auth.css.
 */
final class ViewSupport {
    static final String STYLESHEET = "context://css/competia-auth.css";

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

    /** Native input element with a stable id, so automated testers can find it. */
    static Input input(String id, String type, String placeholder) {
        Input input = new Input();
        input.setId(id);
        input.setType(type);
        input.setPlaceholder(placeholder);
        input.getElement().setAttribute("name", id);
        // Sync every keystroke so Enter / automated form fills never submit a stale value.
        input.setValueChangeMode(ValueChangeMode.EAGER);
        input.addClassName("auth-input");
        return input;
    }

    static NativeLabel label(String text, Input forInput) {
        NativeLabel label = new NativeLabel(text);
        label.setFor(forInput);
        label.addClassName("auth-label");
        return label;
    }

    static NativeButton primaryButton(String id, String text) {
        NativeButton button = new NativeButton(text);
        button.setId(id);
        button.getElement().setAttribute("type", "submit");
        button.addClassName("auth-button");
        return button;
    }

    static Paragraph errorText() {
        Paragraph error = new Paragraph();
        error.setId("form-error");
        error.getElement().setAttribute("role", "alert");
        error.addClassName("auth-error");
        return error;
    }

    static Anchor link(String href, String text) {
        Anchor anchor = new Anchor(href, text);
        anchor.addClassName("auth-link");
        return anchor;
    }

    static Paragraph footer(String text, String href, String linkText) {
        Paragraph footer = new Paragraph(text);
        footer.add(link(href, linkText));
        footer.addClassName("auth-footer");
        return footer;
    }

    /** Full-page dark background with a centred card. */
    static Div page(String title, String subtitle, Component... content) {
        UI ui = UI.getCurrent();
        if (ui != null) ui.getPage().addStyleSheet(STYLESHEET);
        H1 heading = new H1(title);
        heading.addClassName("auth-title");
        Paragraph sub = new Paragraph(subtitle);
        sub.addClassName("auth-subtitle");
        Div card = new Div(heading, sub);
        card.add(content);
        card.addClassName("auth-card");
        Div page = new Div(card);
        page.setSizeFull();
        page.addClassName("auth-page");
        return page;
    }
}
