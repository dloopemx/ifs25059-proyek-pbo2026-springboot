package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import org.delcom.ifs25059springbootcompetia.domain.exception.AuthorizationException;
import org.delcom.ifs25059springbootcompetia.domain.exception.EntityNotFoundException;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.domain.repository.TeamPostRepository;

import java.util.List;
import java.util.Locale;

/** Team Finder workflows independent from HTTP and persistence frameworks. */
public final class TeamManagementUseCase {
    private final TeamPostRepository teams;
    private final TeamApplicationRepository applications;
    private final StudentAccountRepository accounts;

    public TeamManagementUseCase(TeamPostRepository teams, TeamApplicationRepository applications,
                                 StudentAccountRepository accounts) {
        this.teams = teams;
        this.applications = applications;
        this.accounts = accounts;
    }

    public List<TeamPost> listTeams() {
        return teams.findAllByOrderByCreatedAtDesc();
    }

    public TeamPost createTeam(Long ownerId, String title, String description, String category,
                               String requiredSkills, String lookingFor, Integer maxMembers) {
        StudentAccount owner = requireAccount(ownerId);
        if (maxMembers == null || maxMembers < 2 || maxMembers > 10) {
            throw new ValidationException("Jumlah anggota tim harus antara 2 sampai 10 orang.");
        }
        TeamPost team = new TeamPost();
        team.setTitle(requireText(title, "Judul tim wajib diisi.", 120));
        team.setDescription(requireText(description, "Deskripsi tim wajib diisi.", 1200));
        team.setCategory(requireText(category, "Kategori kompetisi wajib diisi.", 100));
        team.setRequiredSkills(clean(requiredSkills));
        team.setLookingFor(clean(lookingFor));
        team.setMaxMembers(maxMembers);
        team.setCurrentMembers(1);
        team.setOwnerId(owner.getId());
        team.setOwnerName(owner.getFullName());
        return teams.save(team);
    }

    public TeamPost updateTeam(Long ownerId, Long teamId, String title, String description, String category,
                               String requiredSkills, String lookingFor, Integer maxMembers) {
        StudentAccount owner = requireAccount(ownerId);
        TeamPost team = teams.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Tim tidak ditemukan."));
        ensureOwner(team, owner);
        if (maxMembers == null || maxMembers < 2 || maxMembers > 10 || maxMembers < team.getCurrentMembers()) {
            throw new ValidationException("Jumlah anggota maksimal harus antara jumlah anggota saat ini dan 10 orang (minimal 2).");
        }
        team.setTitle(requireText(title, "Judul tim wajib diisi.", 120));
        team.setDescription(requireText(description, "Deskripsi tim wajib diisi.", 1200));
        team.setCategory(requireText(category, "Kategori kompetisi wajib diisi.", 100));
        team.setRequiredSkills(clean(requiredSkills));
        team.setLookingFor(clean(lookingFor));
        team.setMaxMembers(maxMembers);
        return teams.save(team);
    }

    public void deleteTeam(Long ownerId, Long teamId) {
        StudentAccount owner = requireAccount(ownerId);
        TeamPost team = teams.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Tim tidak ditemukan."));
        ensureOwner(team, owner);
        if (!teams.deleteById(teamId)) {
            throw new EntityNotFoundException("Tim sudah tidak tersedia.");
        }
    }

    public TeamApplication requestToJoin(Long applicantId, Long teamId, String note) {
        StudentAccount applicant = requireAccount(applicantId);
        TeamPost team = teams.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Tim tidak ditemukan."));
        if (team.getOwnerId().equals(applicant.getId())) {
            throw new ValidationException("Kamu adalah pemilik tim ini.");
        }
        if (team.getCurrentMembers() >= team.getMaxMembers()) {
            throw new ValidationException("Kapasitas tim sudah penuh.");
        }
        if (applications.existsByTeamIdAndApplicantId(teamId, applicant.getId())) {
            throw new ValidationException("Kamu sudah mengirim permintaan bergabung.");
        }
        TeamApplication application = new TeamApplication();
        application.setTeamId(teamId);
        application.setApplicantId(applicant.getId());
        application.setApplicantName(applicant.getFullName());
        application.setNote(clean(note));
        return applications.save(application);
    }

    public List<TeamApplication> listMyApplications(Long applicantId) {
        StudentAccount applicant = requireAccount(applicantId);
        return applications.findByApplicantIdOrderByCreatedAtDesc(applicant.getId());
    }

    public List<TeamApplication> listApplicationsForTeam(Long ownerId, Long teamId) {
        StudentAccount owner = requireAccount(ownerId);
        TeamPost team = teams.findById(teamId)
                .orElseThrow(() -> new EntityNotFoundException("Tim tidak ditemukan."));
        ensureOwner(team, owner);
        return applications.findByTeamIdOrderByCreatedAtDesc(teamId);
    }

    public TeamApplication decideApplication(Long ownerId, Long applicationId, String requestedStatus) {
        StudentAccount owner = requireAccount(ownerId);
        TeamApplication application = applications.findById(applicationId)
                .orElseThrow(() -> new EntityNotFoundException("Permintaan tidak ditemukan."));
        TeamPost team = teams.findById(application.getTeamId())
                .orElseThrow(() -> new EntityNotFoundException("Tim tidak ditemukan."));
        ensureOwner(team, owner);
        if (!"PENDING".equals(application.getStatus())) {
            throw new ValidationException("Permintaan ini sudah diproses.");
        }
        String decision = requestedStatus == null ? "" : requestedStatus.trim().toUpperCase(Locale.ROOT);
        if (!"ACCEPTED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new ValidationException("Status keputusan tidak valid.");
        }
        if ("ACCEPTED".equals(decision)) {
            if (team.getCurrentMembers() >= team.getMaxMembers()) {
                throw new ValidationException("Kapasitas tim sudah penuh.");
            }
            team.setCurrentMembers(team.getCurrentMembers() + 1);
            teams.save(team);
        }
        application.setStatus(decision);
        return applications.save(application);
    }

    public List<TeamPost> listMyTeams(Long ownerId) {
        StudentAccount owner = requireAccount(ownerId);
        return teams.findByOwnerIdOrderByCreatedAtDesc(owner.getId());
    }

    private StudentAccount requireAccount(Long accountId) {
        if (accountId == null) {
            throw new EntityNotFoundException("Akun tidak ditemukan. Silakan masuk kembali.");
        }
        return accounts.findById(accountId)
                .orElseThrow(() -> new EntityNotFoundException("Akun tidak ditemukan."));
    }

    private static void ensureOwner(TeamPost team, StudentAccount account) {
        if (!team.getOwnerId().equals(account.getId())) {
            throw new AuthorizationException("Hanya pemilik tim yang dapat melakukan tindakan ini.");
        }
    }

    private static String requireText(String value, String message, int maxLength) {
        String result = clean(value);
        if (result.isEmpty()) throw new ValidationException(message);
        if (result.length() > maxLength) throw new ValidationException("Panjang data melebihi batas.");
        return result;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }
}
