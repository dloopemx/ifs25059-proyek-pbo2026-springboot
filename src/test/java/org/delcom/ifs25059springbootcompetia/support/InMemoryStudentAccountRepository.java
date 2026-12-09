package org.delcom.ifs25059springbootcompetia.support;

import org.delcom.ifs25059springbootcompetia.domain.entity.StudentAccount;
import org.delcom.ifs25059springbootcompetia.domain.repository.StudentAccountRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** In-memory StudentAccountRepository for unit tests. */
public class InMemoryStudentAccountRepository implements StudentAccountRepository {
    private final Map<Long, StudentAccount> store = new LinkedHashMap<>();
    private long sequence = 1;

    @Override public Optional<StudentAccount> findById(Long id) { return Optional.ofNullable(store.get(id)); }
    @Override public StudentAccount save(StudentAccount account) {
        if (account.getId() == null) account.setId(sequence++);
        store.put(account.getId(), account);
        return account;
    }
    @Override public List<StudentAccount> findAll() { return new ArrayList<>(store.values()); }
    @Override public boolean deleteById(Long id) { return store.remove(id) != null; }
    @Override public Optional<StudentAccount> findByEmailIgnoreCase(String email) {
        return store.values().stream().filter(a -> a.getEmail().equalsIgnoreCase(email)).findFirst();
    }
    @Override public boolean existsByEmailIgnoreCase(String email) { return findByEmailIgnoreCase(email).isPresent(); }

    /** Stores an account as-is (keeps a null createdAt) and returns it. */
    public StudentAccount add(String name, String email, String role) {
        StudentAccount account = new StudentAccount();
        account.setFullName(name);
        account.setEmail(email);
        account.setRole(role);
        account.setPasswordHash("hash:password123");
        return save(account);
    }
}
