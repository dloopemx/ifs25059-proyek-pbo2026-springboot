package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.port.AssistantPort;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import java.util.Map;

public final class ChatAssistantUseCase {
    private final AssistantPort assistantPort;
    public ChatAssistantUseCase(AssistantPort assistantPort) { this.assistantPort = assistantPort; }
    public Map<String, String> execute(String message) {
        if (message == null || message.isBlank()) throw new ValidationException("Pesan tidak boleh kosong.");
        return assistantPort.reply(message.trim());
    }
}
