package org.delcom.ifs25059springbootcompetia.usecase;

import org.delcom.ifs25059springbootcompetia.domain.port.AssistantPort;
import org.delcom.ifs25059springbootcompetia.domain.exception.ValidationException;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatAssistantUseCaseTest {
    @Test void executeRejectsBlankMessages() {
        AssistantPort port = mock(AssistantPort.class);
        ChatAssistantUseCase useCase = new ChatAssistantUseCase(port);
        assertThrows(ValidationException.class, () -> useCase.execute(null));
        assertThrows(ValidationException.class, () -> useCase.execute("  "));
        verifyNoInteractions(port);
    }
    @Test void executeTrimsAndDelegatesMessage() {
        AssistantPort port = mock(AssistantPort.class);
        Map<String,String> expected = Map.of("reply", "ready", "mode", "TEST");
        when(port.reply("halo")).thenReturn(expected);
        assertSame(expected, new ChatAssistantUseCase(port).execute(" halo "));
        verify(port).reply("halo");
    }
}
