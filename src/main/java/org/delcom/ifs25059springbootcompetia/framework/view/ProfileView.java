package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;

/** Protected profile page (/profile) for USER and ADMIN. Guests are redirected to /login. */
@Route("profile")
@PageTitle("Profil — COMPETIA")
public class ProfileView extends Div implements BeforeEnterObserver {
    private final StudentAuthUseCase auth;
    private final Div details = new Div();

    public ProfileView(StudentAuthUseCase auth) {
        this.auth = auth;
        setSizeFull();
        details.setId("profile-details");
        NativeButton logout = ViewSupport.primaryButton("logout-submit", "Keluar");
        logout.addClassName("secondary");
        logout.addClickListener(event -> {
            AuthSession.logout(ViewSupport.currentRequest());
            UI.getCurrent().getPage().setLocation("/login");
        });
        Paragraph back = ViewSupport.footer("", "/", "← Kembali ke COMPETIA");
        add(ViewSupport.page("Profil Saya", "Ubah nama, password, dan foto melalui menu profil di aplikasi utama.",
                details, logout, back));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        StudentAccount account = ViewSupport.currentAccount(auth).orElse(null);
        if (account == null) {
            event.forwardTo("login");
            return;
        }
        details.removeAll();
        details.add(row("Nama", account.getFullName()), row("Email", account.getEmail()), row("Role", account.getRole()),
                row("Universitas", account.getUniversity()), row("Program studi", account.getMajor()));
    }

    private static Div row(String label, String value) {
        Span name = new Span(label);
        name.addClassName("profile-label");
        Span text = new Span(value == null || value.isBlank() ? "-" : value);
        text.addClassName("profile-value");
        Div row = new Div(name, text);
        row.addClassName("profile-row");
        return row;
    }
}
