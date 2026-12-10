package org.delcom.ifs25059springbootcompetia.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import com.vaadin.flow.server.VaadinServletRequest;
import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;
import org.delcom.ifs25059springbootcompetia.framework.auth.AuthSession;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.stream.Collectors;

/** Read-only administration page (/admin-overview, alias /users; ADMIN only, guests go to /login): accounts, team posts and join-request activity of other users. */
@Route("admin-overview")
@RouteAlias("users")
@PageTitle("COMPETIA — Admin")
public class AdminOverviewView extends VerticalLayout implements BeforeEnterObserver {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");
    private final StudentAccountRepository accounts;
    private final TeamPostRepository teams;
    private final TeamApplicationRepository applications;
    private final Grid<StudentAccount> userGrid = new Grid<>(StudentAccount.class, false);
    private final Grid<TeamPost> teamGrid = new Grid<>(TeamPost.class, false);
    private final Grid<TeamApplication> applicationGrid = new Grid<>(TeamApplication.class, false);
    private Map<Long, String> teamTitles = Map.of();

    public AdminOverviewView(StudentAccountRepository accounts, TeamPostRepository teams,
                             TeamApplicationRepository applications) {
        this.accounts = accounts;
        this.teams = teams;
        this.applications = applications;
        setSizeFull();
        Anchor back = new Anchor("/", "← Kembali ke COMPETIA");
        back.setId("admin-back");
        add(back, new H2("COMPETIA Administration"));
        add(new Paragraph("Daftar akun, posting tim, dan aktivitas pengajuan bergabung seluruh pengguna. Halaman ini hanya-baca untuk ADMIN."));

        userGrid.addColumn(StudentAccount::getFullName).setHeader("Nama").setAutoWidth(true).setSortable(true);
        userGrid.addColumn(StudentAccount::getEmail).setHeader("Email").setAutoWidth(true);
        userGrid.addColumn(StudentAccount::getRole).setHeader("Role").setAutoWidth(true);
        userGrid.addColumn(account -> valueOrEmpty(account.getUniversity())).setHeader("Universitas").setAutoWidth(true);
        userGrid.addColumn(account -> valueOrEmpty(account.getMajor())).setHeader("Program Studi").setAutoWidth(true);
        userGrid.addColumn(account -> format(account.getCreatedAt())).setHeader("Terdaftar").setAutoWidth(true);
        userGrid.setWidthFull();

        teamGrid.addColumn(TeamPost::getTitle).setHeader("Nama Tim").setAutoWidth(true);
        teamGrid.addColumn(TeamPost::getCategory).setHeader("Kategori").setAutoWidth(true);
        teamGrid.addColumn(TeamPost::getOwnerName).setHeader("Pemilik").setAutoWidth(true);
        teamGrid.addColumn(team -> team.getCurrentMembers() + " / " + team.getMaxMembers()).setHeader("Anggota").setAutoWidth(true);
        teamGrid.addColumn(team -> format(team.getCreatedAt())).setHeader("Dibuat").setAutoWidth(true);
        teamGrid.setWidthFull();

        applicationGrid.addColumn(TeamApplication::getApplicantName).setHeader("Pemohon").setAutoWidth(true);
        applicationGrid.addColumn(app -> teamTitles.getOrDefault(app.getTeamId(), "#" + app.getTeamId())).setHeader("Tim").setAutoWidth(true);
        applicationGrid.addColumn(TeamApplication::getStatus).setHeader("Status").setAutoWidth(true);
        applicationGrid.addColumn(app -> valueOrEmpty(app.getNote())).setHeader("Catatan").setFlexGrow(1);
        applicationGrid.addColumn(app -> format(app.getCreatedAt())).setHeader("Waktu").setAutoWidth(true);
        applicationGrid.setWidthFull();

        add(new H3("Akun Mahasiswa"), userGrid, new H3("Team Finder"), teamGrid,
                new H3("Aktivitas Pengajuan Bergabung"), applicationGrid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        VaadinServletRequest current = VaadinServletRequest.getCurrent();
        HttpSession session = current == null ? null : current.getHttpServletRequest().getSession(false);
        Long id = AuthSession.accountId(session);
        StudentAccount account = id == null ? null : accounts.findById(id).orElse(null);
        if (account == null) {
            event.forwardTo("login");
            return;
        }
        if (!"ADMIN".equalsIgnoreCase(account.getRole())) {
            event.forwardTo("");
            return;
        }
        var teamList = teams.findAllByOrderByCreatedAtDesc();
        teamTitles = teamList.stream().collect(Collectors.toMap(TeamPost::getId, TeamPost::getTitle, (a, b) -> a));
        userGrid.setItems(accounts.findAll());
        teamGrid.setItems(teamList);
        applicationGrid.setItems(applications.findAll());
    }

    private static String valueOrEmpty(String value) { return value == null ? "" : value; }

    private static String format(LocalDateTime time) { return time == null ? "" : TIME.format(time); }
}
