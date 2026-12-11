package org.delcom.ifs25059springbootcompetia.config;

import org.delcom.ifs25059springbootcompetia.adapter.storage.LocalFileStorage;
import org.delcom.ifs25059springbootcompetia.domain.entity.StudentProfile;
import org.delcom.ifs25059springbootcompetia.domain.entity.RecommendationResponse;
import org.delcom.ifs25059springbootcompetia.support.FakePasswordHasher;
import org.delcom.ifs25059springbootcompetia.support.InMemorySavedRecommendationSetRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryStudentAccountRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamApplicationRepository;
import org.delcom.ifs25059springbootcompetia.support.InMemoryTeamPostRepository;
import org.delcom.ifs25059springbootcompetia.support.TestHttp;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationTest {

    @Test void appConfigWiresAllUseCases() {
        AppConfig config = new AppConfig();
        InMemoryStudentAccountRepository accounts = new InMemoryStudentAccountRepository();
        assertNotNull(config.studentAuthUseCase(accounts, new FakePasswordHasher()));
        RecommendationResponse canned = new RecommendationResponse("TEST", "p", List.of());
        assertSame(canned, config.recommendCompetitionsUseCase(profile -> canned).execute(new StudentProfile()));
        assertEquals("ok", config.chatAssistantUseCase(message -> Map.of("reply", "ok")).execute("hi").get("reply"));
        assertNotNull(config.teamManagementUseCase(new InMemoryTeamPostRepository(), new InMemoryTeamApplicationRepository(), accounts));
        assertNotNull(config.saveRecommendationsUseCase(accounts, new InMemorySavedRecommendationSetRepository()));
    }

    @Test void corsAllowsOnlyConfiguredOriginsWithCredentials() {
        CorsConfig config = new CorsConfig(" http://localhost:5173 , ,https://competia.delcom.org ");
        ExposedCorsRegistry registry = new ExposedCorsRegistry();
        config.addCorsMappings(registry);
        CorsConfiguration api = registry.configurations().get("/api/**");
        assertEquals(List.of("http://localhost:5173", "https://competia.delcom.org"), api.getAllowedOrigins());
        assertTrue(api.getAllowCredentials());
        assertTrue(api.getAllowedMethods().contains("DELETE"));
    }

    @Test void uploadsAreServedFromTheStorageDirectory() throws Exception {
        Path existing = Files.createTempDirectory("competia-web");
        for (String directory : new String[] {existing.toString(), existing.resolve("not-created-yet").toString()}) {
            ResourceHandlerRegistry registry = new ResourceHandlerRegistry(new GenericApplicationContext(), null);
            new WebConfig(new LocalFileStorage(directory)).addResourceHandlers(registry);
            assertTrue(registry.hasMappingForPattern("/uploads/**"));
        }
    }

    @Test void csrfTokenIsRequiredOnlyForStateChangingApiCalls() {
        assertTrue(SecurityConfig.requiresCsrfToken(new TestHttp.FakeRequest().call("POST", "/api/auth/login").asRequest()));
        assertTrue(SecurityConfig.requiresCsrfToken(new TestHttp.FakeRequest().call("DELETE", "/api/teams/1").asRequest()));
        assertFalse(SecurityConfig.requiresCsrfToken(new TestHttp.FakeRequest().call("GET", "/api/teams").asRequest()));
        assertFalse(SecurityConfig.requiresCsrfToken(new TestHttp.FakeRequest().call("POST", "/").parameter("v-r", "uidl").asRequest()));
    }

    /** Exposes the protected registry content for assertions. */
    static final class ExposedCorsRegistry extends CorsRegistry {
        Map<String, CorsConfiguration> configurations() { return getCorsConfigurations(); }
    }
}
