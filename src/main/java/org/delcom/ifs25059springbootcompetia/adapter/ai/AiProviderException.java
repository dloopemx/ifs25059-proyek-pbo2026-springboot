package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.delcom.ifs25059springbootcompetia.domain.exception.DomainException;

/** Failure reported by the OpenAI-compatible provider; status is -1 when no HTTP response was received. */
public final class AiProviderException extends DomainException {
    private final int status;

    public AiProviderException(int status, String message) {
        super(message);
        this.status = status;
    }

    public AiProviderException(int status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public int getStatus() { return status; }
}
