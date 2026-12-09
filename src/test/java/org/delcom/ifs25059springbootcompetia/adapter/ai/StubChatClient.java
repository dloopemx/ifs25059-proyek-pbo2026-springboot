package org.delcom.ifs25059springbootcompetia.adapter.ai;

import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.function.Supplier;

/** OpenAiChatClient double that never performs HTTP: returns or throws whatever the test supplies. */
class StubChatClient extends OpenAiChatClient {
    private final Supplier<String> response;
    String lastSystemPrompt;
    String lastUserPrompt;

    StubChatClient(String apiKey, Supplier<String> response) {
        super(JsonMapper.builder().build(), null, apiKey, null);
        this.response = response;
    }

    @Override
    public String complete(String systemPrompt, String userPrompt, double temperature, Duration timeout) {
        lastSystemPrompt = systemPrompt;
        lastUserPrompt = userPrompt;
        return response.get();
    }
}
