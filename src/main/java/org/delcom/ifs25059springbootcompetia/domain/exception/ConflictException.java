package org.delcom.ifs25059springbootcompetia.domain.exception;

/** Raised when data conflicts with an existing record, for example a registered email. */
public final class ConflictException extends DomainException {
    public ConflictException(String message) { super(message); }
}
