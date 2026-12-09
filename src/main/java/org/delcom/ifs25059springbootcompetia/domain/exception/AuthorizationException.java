package org.delcom.ifs25059springbootcompetia.domain.exception;

/** Raised when an authenticated user attempts an operation outside their permissions. */
public final class AuthorizationException extends DomainException {
    public AuthorizationException(String message) { super(message); }
}
