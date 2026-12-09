package org.delcom.ifs25059springbootcompetia.domain.repository;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamApplication;
import java.util.List;

public interface TeamApplicationRepository extends IRepository<TeamApplication, Long> {
    boolean existsByTeamIdAndApplicantId(Long teamId, Long applicantId);
    List<TeamApplication> findByApplicantIdOrderByCreatedAtDesc(Long applicantId);
    List<TeamApplication> findByTeamIdOrderByCreatedAtDesc(Long teamId);
}
