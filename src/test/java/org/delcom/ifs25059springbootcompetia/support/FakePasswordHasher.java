package org.delcom.ifs25059springbootcompetia.support;

import org.delcom.ifs25059springbootcompetia.domain.port.PasswordHasher;

/** Deterministic, fast password hasher for unit tests ("hash:" + raw). */
public class FakePasswordHasher implements PasswordHasher {
    @Override public String hash(String rawPassword) { return "hash:" + rawPassword; }
    @Override public boolean matches(String rawPassword, String passwordHash) { return hash(rawPassword).equals(passwordHash); }
}
