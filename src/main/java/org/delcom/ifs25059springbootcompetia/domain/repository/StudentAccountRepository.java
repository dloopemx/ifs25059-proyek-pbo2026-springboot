package org.delcom.ifs25059springbootcompetia.domain.repository;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import java.util.Optional;

public interface StudentAccountRepository extends IRepository<StudentAccount, Long> {
    Optional<StudentAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
}
