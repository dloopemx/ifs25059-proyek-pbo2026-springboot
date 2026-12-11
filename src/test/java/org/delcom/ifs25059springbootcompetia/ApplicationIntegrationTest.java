package org.delcom.ifs25059springbootcompetia;

import jakarta.servlet.Filter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Full Spring context on H2 (MODE=PostgreSQL) with the real security filter chain. No real AI calls. */
@ActiveProfiles("test")
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:competia_it;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "OPENAI_KEY=",
        "COMPETIA_AI_KEY=",
        "ROOT_EMAIL=root@competia.test",
        "ROOT_PASSWORD=RootPassword123",
        "ROOT_NAME=Root Admin",
        "app.upload-dir=target/it-uploads",
        "vaadin.launch-browser=false"
})
class ApplicationIntegrationTest {
    @Autowired private WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach void setUp() {
        Filter security = context.getBean("springSecurityFilterChain", Filter.class);
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
    }

    /** Session that already holds a CSRF token, as the React client gets it from GET /api/auth/csrf. */
    private record Csrf(MockHttpSession session, String token) { }

    private Csrf csrf() throws Exception {
        MvcResult result = mvc.perform(get("/api/auth/csrf")).andExpect(status().isOk()).andReturn();
        String body = result.getResponse().getContentAsString();
        String token = body.replaceFirst("^.*\"token\"\\s*:\\s*\"([^\"]+)\".*$", "$1");
        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session, "CSRF token must be stored in the session");
        return new Csrf(session, token);
    }

    @Test void reactClientMayBeFramedBySameOriginVaadinView() throws Exception {
        mvc.perform(get("/api/recommendations/health"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Frame-Options", "SAMEORIGIN"))
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test void stateChangingRequestsWithoutCsrfTokenAreRejected() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"root@competia.test\",\"password\":\"RootPassword123\"}"))
                .andExpect(status().isForbidden());
    }

    @Test void registerThenReadOwnProfileAndRejectDuplicateEmail() throws Exception {
        Csrf csrf = csrf();
        String body = "{\"fullName\":\"Ani\",\"email\":\"ani@competia.test\",\"password\":\"Password123\",\"university\":\"IT Del\",\"major\":\"IF\"}";
        mvc.perform(post("/api/auth/register").session(csrf.session()).header("X-XSRF-TOKEN", csrf.token())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andReturn();
        MockHttpSession session = csrf.session();
        assertNotNull(session);
        mvc.perform(get("/api/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ani@competia.test"));
        mvc.perform(get("/api/admin/users").session(session)).andExpect(status().isForbidden());

        mvc.perform(post("/api/auth/register").session(csrf.session()).header("X-XSRF-TOKEN", csrf.token())
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/auth/register").session(csrf.session()).header("X-XSRF-TOKEN", csrf.token())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"fullName\":\"B\",\"email\":\"bukan-email\",\"password\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test void seededRootAdminCanReadAdministrationData() throws Exception {
        Csrf csrf = csrf();
        mvc.perform(post("/api/auth/login").session(csrf.session()).header("X-XSRF-TOKEN", csrf.token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"root@competia.test\",\"password\":\"RootPassword123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andReturn();
        MockHttpSession session = csrf.session();
        mvc.perform(get("/api/admin/users").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/admin/applications").session(session)).andExpect(status().isOk());
    }

    @Test void publicMatcherWorksWithoutAiKeyUsingLocalEngine() throws Exception {
        Csrf csrf = csrf();
        MvcResult async = mvc.perform(post("/api/recommendations/match").session(csrf.session())
                        .header("X-XSRF-TOKEN", csrf.token()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"studentName\":\"Ani\",\"teamPreference\":\"TEAM\"}"))
                .andReturn();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.asyncDispatch(async))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.engineMode").value("COMPETIA_SMART_FALLBACK_ENGINE"))
                .andExpect(jsonPath("$.recommendations.length()").value(6));
    }
}
