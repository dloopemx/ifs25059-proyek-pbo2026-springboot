package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
import org.delcom.ifs25059springbootcompetia.usecase.StudentAuthUseCase;

import java.util.List;

/** Protected summary page (/dashboard) for USER and ADMIN. Guests are redirected to /login. */
@Route("dashboard")
@PageTitle("Dashboard — COMPETIA")
public class DashboardView extends Div implements BeforeEnterObserver {
    private final StudentAuthUseCase auth;
    private final TeamPostRepository teams;
    private final TeamApplicationRepository applications;
    private final Div cards = new Div();
    private final Paragraph greeting = new Paragraph();

    public DashboardView(StudentAuthUseCase auth, TeamPostRepository teams, TeamApplicationRepository applications) {
        this.auth = auth;
        this.teams = teams;
        this.applications = applications;
        setSizeFull();
        cards.setId("dashboard-summary");
        cards.addClassName("dashboard-grid");
        H2 section = new H2("Ringkasan Team Finder");
        section.addClassName("auth-label");
        add(ViewSupport.page("Dashboard", "Ringkasan aktivitas Anda di COMPETIA.", greeting, section, cards,
                ViewSupport.footer("Buka aplikasi lengkap: ", "/", "COMPETIA"),
                ViewSupport.footer("Kelola akun: ", "/profile", "Profil Saya")));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        StudentAccount account = ViewSupport.currentAccount(auth).orElse(null);
        if (account == null) {
            event.forwardTo("login");
            return;
        }
        greeting.setText("Halo, " + account.getFullName() + " (" + account.getRole() + ")");
        List<TeamPost> all = teams.findAllByOrderByCreatedAtDesc();
        long open = all.stream().filter(team -> team.getCurrentMembers() < team.getMaxMembers()).count();
        long mine = all.stream().filter(team -> account.getId().equals(team.getOwnerId())).count();
        int myRequests = applications.findByApplicantIdOrderByCreatedAtDesc(account.getId()).size();
        cards.removeAll();
        cards.add(card("Total Tim", all.size()), card("Tim Masih Membuka Slot", open),
                card("Tim Saya", mine), card("Pengajuan Saya", myRequests));
    }

    private static Div card(String label, long value) {
        Span name = new Span(label);
        name.addClassName("profile-label");
        Span number = new Span(String.valueOf(value));
        number.addClassName("dashboard-value");
        Div card = new Div(name, number);
        card.addClassName("dashboard-card");
        return card;
    }
}
