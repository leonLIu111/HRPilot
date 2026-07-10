package com.miaopin.modules.auth;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.servlet.http.Cookie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:miaopin-auth;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "miaopin.ai.provider=mock",
        "miaopin.auth.username=test-admin",
        "miaopin.auth.password=test-password",
        "miaopin.auth.display-name=测试管理员",
        "miaopin.auth.remember-key=test-remember-key-at-least-32-characters"
})
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void protectedApiRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/v1/jobs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40002));
    }

    @Test
    void csrfRejectsUnsafeRequestWithoutToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-admin","password":"test-password","rememberMe":false}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(40001));
    }

    @Test
    void anonymousMeReturnsUnauthorizedAndInitializesCsrfCookie() throws Exception {
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40002))
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void rejectsWrongCredentialsWithoutAccountEnumeration() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-admin","password":"wrong","rememberMe":false}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(40002))
                .andExpect(jsonPath("$.message").value("账号或密码不正确"));
    }

    @Test
    void loginRestoresCurrentUserAndProtectedApi() throws Exception {
        MvcResult login = login(false);
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(get("/api/v1/auth/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value("personal-admin"))
                .andExpect(jsonPath("$.data.username").value("test-admin"))
                .andExpect(jsonPath("$.data.displayName").value("测试管理员"))
                .andExpect(jsonPath("$.data.role").value("ADMIN"));

        mockMvc.perform(get("/api/v1/jobs").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void rememberMeIssuesDedicatedCookie() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-admin","password":"test-password","rememberMe":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().stringValues(
                        "Set-Cookie", hasItem(containsString("miaopin-remember="))))
                .andExpect(header().stringValues("Set-Cookie", hasItem(containsString("SameSite=Lax"))));
    }

    @Test
    void rememberMeCookieRestoresAuthenticationWithoutSession() throws Exception {
        MvcResult login = login(true);
        String setCookie = login.getResponse().getHeader("Set-Cookie");
        assertThat(setCookie).isNotBlank();
        String prefix = "miaopin-remember=";
        int valueStart = setCookie.indexOf(prefix) + prefix.length();
        int valueEnd = setCookie.indexOf(';', valueStart);
        String rememberValue = setCookie.substring(valueStart, valueEnd);

        mockMvc.perform(get("/api/v1/auth/me")
                        .cookie(new Cookie("miaopin-remember", rememberValue)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("test-admin"));
    }

    @Test
    void logoutRequiresCsrfAndInvalidatesSession() throws Exception {
        MvcResult login = login(false);
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        assertThat(session).isNotNull();

        mockMvc.perform(post("/api/v1/auth/logout").session(session))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/logout").session(session).with(csrf()))
                .andExpect(status().isOk());

        assertThat(session.isInvalid()).isTrue();
    }

    private MvcResult login(boolean rememberMe) throws Exception {
        return mockMvc.perform(post("/api/v1/auth/login").with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"test-admin","password":"test-password","rememberMe":%s}
                                """.formatted(rememberMe)))
                .andExpect(status().isOk())
                .andReturn();
    }
}
