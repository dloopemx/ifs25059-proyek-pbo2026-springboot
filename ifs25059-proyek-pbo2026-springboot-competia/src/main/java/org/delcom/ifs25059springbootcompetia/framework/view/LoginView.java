package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;

/** Public login page (/login). Signed-in users are redirected to /. */
@Route("login")
@PageTitle("Masuk — COMPETIA")
public class LoginView extends Div implements BeforeEnterObserver {
    private final StudentAuthUseCase auth;

    public LoginView(StudentAuthUseCase auth) {
        this.auth = auth;
        setSizeFull();
        Input username = ViewSupport.input("login-username", "text", "email@kampus.ac.id");
        username.getElement().setAttribute("autocomplete", "username");
        Input password = ViewSupport.input("login-password", "password", "Password");
        password.getElement().setAttribute("autocomplete", "current-password");
        Paragraph error = ViewSupport.errorText();
        NativeButton submit = ViewSupport.primaryButton("login-submit", "Masuk");
        submit.addClickListener(event -> login(username.getValue(), password.getValue(), error));
        submit.addClickShortcut(Key.ENTER);

        Paragraph footer = new Paragraph("Belum punya akun? ");
        footer.add(ViewSupport.link("/register", "Daftar"));
        footer.getStyle().set("font-size", "14px").set("color", "#94a3b8").set("margin", "18px 0 0");
        add(ViewSupport.page("Masuk ke COMPETIA", "Gunakan email dan password akun Anda.",
                ViewSupport.label("Email / Username", username), username,
                ViewSupport.label("Password", password), password, error, submit, footer));
    }

    private void login(String email, String password, Paragraph error) {
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            error.setText("Email dan password wajib diisi.");
            return;
        }
        auth.authenticate(email.trim(), password).ifPresentOrElse(account -> {
            AuthSession.authenticate(ViewSupport.currentRequest(), account.getId());
            // Full reload so the React client and every page see the new session cookie.
            UI.getCurrent().getPage().setLocation("/");
        }, () -> error.setText("Email atau password tidak sesuai."));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (ViewSupport.currentAccount(auth).isPresent()) event.forwardTo("");
    }
}
