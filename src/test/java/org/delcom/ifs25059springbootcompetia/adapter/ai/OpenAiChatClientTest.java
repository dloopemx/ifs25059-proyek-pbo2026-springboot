package org.delcom.ifs25059springbootcompetia.adapter.ai;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/** Uses a local mock HTTP server: no real AI provider is ever called. */
class OpenAiChatClientTest {
    private HttpServer server;
    private int status;
    private String body;
    private String receivedAuthorization;
    private String receivedBody;

    @BeforeEach void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            receivedAuthorization = exchange.getRequestHeaders().getFirst("Authorization");
            receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) { out.write(bytes); }
        });
        server.createContext("/slow/chat/completions", exchange -> {
            try { Thread.sleep(3000); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
        });
        server.start();
    }

    @AfterEach void stopServer() { server.stop(0); }

    private String baseUrl() { return "http://127.0.0.1:" + server.getAddress().getPort(); }

    private OpenAiChatClient client(String endpoint) {
        return new OpenAiChatClient(JsonMapper.builder().build(), endpoint, " test-key ", " test-model ");
    }

    @Test void endpointAcceptsBaseUrlOrFullUrlAndDefaultsWhenBlank() {
        assertEquals(OpenAiChatClient.DEFAULT_ENDPOINT, OpenAiChatClient.normalizeEndpoint(null));
        assertEquals(OpenAiChatClient.DEFAULT_ENDPOINT, OpenAiChatClient.normalizeEndpoint("  "));
        assertEquals("http://ai.local/v1/chat/completions", OpenAiChatClient.normalizeEndpoint("http://ai.local/v1"));
        assertEquals("http://ai.local/v1/chat/completions", OpenAiChatClient.normalizeEndpoint("http://ai.local/v1/"));
        assertEquals("http://ai.local/v1/chat/completions", OpenAiChatClient.normalizeEndpoint(" http://ai.local/v1/chat/completions "));
    }

    @Test void keyAndModelAreNormalised() {
        OpenAiChatClient unconfigured = new OpenAiChatClient(JsonMapper.builder().build(), null, null, null);
        assertFalse(unconfigured.isConfigured());
        assertEquals(OpenAiChatClient.DEFAULT_MODEL, unconfigured.getModel());
        assertEquals(OpenAiChatClient.DEFAULT_ENDPOINT, unconfigured.getEndpoint());
        OpenAiChatClient blankModel = new OpenAiChatClient(JsonMapper.builder().build(), "", "  ", " ");
        assertFalse(blankModel.isConfigured());
        assertEquals(OpenAiChatClient.DEFAULT_MODEL, blankModel.getModel());
        OpenAiChatClient configured = client(baseUrl() + "/v1");
        assertTrue(configured.isConfigured());
        assertEquals("test-model", configured.getModel());
    }

    @Test void completeSendsBearerKeyAndReturnsAssistantText() {
        status = 200;
        body = "{\"choices\":[{\"message\":{\"content\":\"  Halo dari AI  \"}}]}";
        String reply = client(baseUrl() + "/v1").complete("system", "user", 0.5, Duration.ofSeconds(5));
        assertEquals("Halo dari AI", reply);
        assertEquals("Bearer test-key", receivedAuthorization);
        assertTrue(receivedBody.contains("\"model\":\"test-model\""));
        assertTrue(receivedBody.contains("\"content\":\"user\""));
    }

    @Test void nonOkStatusIsReportedWithItsCode() {
        status = 429;
        body = "{\"error\":\"rate limit\"}";
        AiProviderException error = assertThrows(AiProviderException.class,
                () -> client(baseUrl() + "/v1").complete("s", "u", 0.5, Duration.ofSeconds(5)));
        assertEquals(429, error.getStatus());
    }

    @Test void emptyContentIsRejected() {
        status = 200;
        body = "{\"choices\":[]}";
        AiProviderException error = assertThrows(AiProviderException.class,
                () -> client(baseUrl() + "/v1").complete("s", "u", 0.5, Duration.ofSeconds(5)));
        assertEquals(200, error.getStatus());
    }

    @Test void connectionFailureIsWrappedAsDomainError() {
        String closed = baseUrl() + "/v1";
        server.stop(0);
        AiProviderException error = assertThrows(AiProviderException.class,
                () -> client(closed).complete("s", "u", 0.5, Duration.ofSeconds(5)));
        assertEquals(-1, error.getStatus());
        assertNotNull(error.getCause());
    }

    @Test void interruptedCallRestoresInterruptFlag() {
        OpenAiChatClient slow = client(baseUrl() + "/slow");
        Thread.currentThread().interrupt();
        try {
            AiProviderException error = assertThrows(AiProviderException.class,
                    () -> slow.complete("s", "u", 0.5, Duration.ofSeconds(10)));
            assertEquals(-1, error.getStatus());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
