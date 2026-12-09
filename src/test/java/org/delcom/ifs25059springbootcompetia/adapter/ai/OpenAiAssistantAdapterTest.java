package org.delcom.ifs25059springbootcompetia.adapter.ai;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class OpenAiAssistantAdapterTest {

    @Test void usesProviderWhenConfigured() {
        StubChatClient chat = new StubChatClient("key", () -> "Jawaban AI");
        Map<String, String> reply = new OpenAiAssistantAdapter(chat).reply("Halo");
        assertEquals("Jawaban AI", reply.get("reply"));
        assertEquals(OpenAiAssistantAdapter.MODE_AI, reply.get("mode"));
        assertEquals(OpenAiAssistantAdapter.SYSTEM_PROMPT, chat.lastSystemPrompt);
        assertEquals("Halo", chat.lastUserPrompt);
    }

    @Test void fallsBackWhenProviderFails() {
        StubChatClient chat = new StubChatClient("key", () -> { throw new AiProviderException(500, "down"); });
        Map<String, String> reply = new OpenAiAssistantAdapter(chat).reply("bantu persiapan lomba");
        assertEquals(OpenAiAssistantAdapter.MODE_FALLBACK, reply.get("mode"));
        assertTrue(reply.get("reply").startsWith("Mulailah dengan membaca panduan"));
    }

    @Test void fallsBackWithoutCallingProviderWhenNotConfigured() {
        StubChatClient chat = new StubChatClient("", () -> { throw new AssertionError("must not be called"); });
        Map<String, String> reply = new OpenAiAssistantAdapter(chat).reply("Apa kabar?");
        assertEquals(OpenAiAssistantAdapter.MODE_FALLBACK, reply.get("mode"));
        assertEquals(OpenAiAssistantAdapter.DEFAULT_REPLY, reply.get("reply"));
    }

    @Test void keywordGuidanceCoversEachTopic() {
        assertTrue(OpenAiAssistantAdapter.fallback("Cara cari TIM?").startsWith("Untuk membentuk tim"));
        assertTrue(OpenAiAssistantAdapter.fallback("butuh anggota").startsWith("Untuk membentuk tim"));
        assertTrue(OpenAiAssistantAdapter.fallback("my team").startsWith("Untuk membentuk tim"));
        assertTrue(OpenAiAssistantAdapter.fallback("cv saya").startsWith("Portofolio"));
        assertTrue(OpenAiAssistantAdapter.fallback("roadmap belajar").startsWith("Mulailah"));
        assertTrue(OpenAiAssistantAdapter.fallback("rekomendasi lomba").startsWith("Gunakan AI Matcher"));
        assertTrue(OpenAiAssistantAdapter.fallback("kapan deadline?").startsWith("Catat deadline"));
        assertEquals(OpenAiAssistantAdapter.DEFAULT_REPLY, OpenAiAssistantAdapter.fallback("halo"));
    }
}
