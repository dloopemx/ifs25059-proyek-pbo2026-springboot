package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.NativeButton;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;

/** Public registration page (/register). New accounts get the USER role. */
@Route("register")
@PageTitle("Daftar — COMPETIA")
public class RegisterView extends Div implements BeforeEnterObserver {
    private final StudentAuthUseCase auth;

    public RegisterView(StudentAuthUseCase auth) {
        this.auth = auth;
        setSizeFull();
        Input fullName = ViewSupport.input("register-fullname", "text", "Nama lengkap");
        Input email = ViewSupport.input("register-email", "email", "email@kampus.ac.id");
        Input password = ViewSupport.input("register-password", "password", "Minimal 8 karakter");
        Input university = ViewSupport.input("register-university", "text", "Universitas (opsional)");
        Input major = ViewSupport.input("register-major", "text", "Program studi (opsional)");
        Paragraph error = ViewSupport.errorText();
        NativeButton submit = ViewSupport.primaryButton("register-submit", "Daftar");
        submit.addClickListener(event -> {
            try {
                StudentAccount account = auth.register(fullName.getValue(), email.getValue(), password.getValue(),
                        university.getValue(), major.getValue());
                AuthSession.authenticate(ViewSupport.currentRequest(), account.getId());
                UI.getCurrent().getPage().setLocation("/");
            } catch (DomainException exception) {
                error.setText(exception.getMessage());
            }
        });
        Paragraph footer = new Paragraph("Sudah punya akun? ");
        footer.add(ViewSupport.link("/login", "Masuk"));
        footer.getStyle().set("font-size", "14px").set("color", "#94a3b8").set("margin", "18px 0 0");
        add(ViewSupport.page("Buat akun COMPETIA", "Akun baru otomatis berperan USER.",
                ViewSupport.label("Nama lengkap", fullName), fullName,
                ViewSupport.label("Email", email), email,
                ViewSupport.label("Password", password), password,
                ViewSupport.label("Universitas", university), university,
                ViewSupport.label("Program studi", major), major, error, submit, footer));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (ViewSupport.currentAccount(auth).isPresent()) event.forwardTo("");
    }
}
