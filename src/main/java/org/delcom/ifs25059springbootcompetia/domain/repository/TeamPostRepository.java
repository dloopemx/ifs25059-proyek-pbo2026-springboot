package org.delcom.ifs25059springbootcompetia.domain.repository;

import org.delcom.ifs25059springbootcompetia.domain.entity.TeamPost;
import java.util.List;

public interface TeamPostRepository extends IRepository<TeamPost, Long> {
    List<TeamPost> findAllByOrderByCreatedAtDesc();
    List<TeamPost> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
