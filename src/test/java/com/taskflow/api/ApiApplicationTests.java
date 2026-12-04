package com.taskflow.api;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:taskflow-login;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "taskflow.security.jwt.secret=" + ApiApplicationTests.TEST_KEY,
        "TASKFLOW_INITIAL_USERNAME=ana",
        "TASKFLOW_INITIAL_PASSWORD=prueba-123"
})
@AutoConfigureMockMvc
class ApiApplicationTests {
    static final String TEST_KEY = "AAECAwQFBgcICQoLDA0ODxAREhMUFRYXGBkaGxwdHh8=";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void configuredOriginsCanPreflightWithoutJwt() throws Exception {
        for (String origin : new String[]{"http://localhost:3000", "http://localhost:5173"}) {
            mvc.perform(options("/api/v1/tasks")
                            .header(HttpHeaders.ORIGIN, origin)
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "Authorization, Content-Type"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origin))
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "3600"));
        }
    }

    @Test
    void unlistedOriginCannotPreflight() throws Exception {
        mvc.perform(options("/api/v1/tasks")
                        .header(HttpHeaders.ORIGIN, "http://localhost:4000")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    void allowedOriginReceivesExposedHeadersAndStillNeedsJwt() throws Exception {
        mvc.perform(get("/api/v1/tasks").header(HttpHeaders.ORIGIN, "http://localhost:3000"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Authorization, Location"));
    }

    @Test
    void loginReturnsSignedJwtAndGrantsAccessToResources() throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ana","password":"prueba-123"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn().getResponse().getContentAsString();

        var response = objectMapper.readTree(body);
        assertThat(response.path("tokenType").asText()).isEqualTo("Bearer");
        String[] jwt = response.path("token").asText().split("\\.");
        assertThat(jwt).hasSize(3);
        var decoder = Base64.getUrlDecoder();
        assertThat(objectMapper.readTree(decoder.decode(jwt[0])).path("alg").asText()).isEqualTo("HS256");
        var claims = objectMapper.readTree(decoder.decode(jwt[1]));
        assertThat(claims.path("sub").asText()).isEqualTo("ana");
        assertThat(claims.path("role").asText()).isEqualTo("USER");
        assertThat(claims.path("exp").asLong() - claims.path("iat").asLong()).isEqualTo(28_800);

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(Base64.getDecoder().decode(TEST_KEY), "HmacSHA256"));
        byte[] signed = mac.doFinal((jwt[0] + "." + jwt[1]).getBytes(StandardCharsets.US_ASCII));
        assertThat(decoder.decode(jwt[2])).isEqualTo(signed);

        String authorization = "Bearer " + response.path("token").asText();
        mvc.perform(get("/api/v1/tasks").header("Authorization", authorization))
                .andExpect(status().isOk());
        mvc.perform(get("/api/v1/categories").header("Authorization", authorization))
                .andExpect(status().isOk());

        jwt[2] = (jwt[2].startsWith("A") ? "B" : "A") + jwt[2].substring(1);
        mvc.perform(get("/api/v1/tasks").header("Authorization", "Bearer " + String.join(".", jwt)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void protectedResourceRejectsMissingToken() throws Exception {
        mvc.perform(get("/api/v1/tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.path").value("/api/v1/tasks"))
                .andExpect(jsonPath("$.message").value("Envía un token JWT en el encabezado Authorization: Bearer <token>."));
    }

    @Test
    void protectedResourceRejectsExpiredToken() throws Exception {
        var key = Keys.hmacShaKeyFor(Base64.getDecoder().decode(TEST_KEY));
        String token = Jwts.builder()
                .setSubject("ana")
                .setIssuer("taskflow-api")
                .setExpiration(Date.from(Instant.now().minusSeconds(60)))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();

        mvc.perform(get("/api/v1/tasks").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("El token JWT es inválido o ha expirado."));
    }

    @Test
    void swaggerUiIsPublic() throws Exception {
        mvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.RegisterRequestDTO.properties.role.default")
                        .value("USER"))
                .andExpect(jsonPath("$.components.schemas.RegisterRequestDTO.properties.role.enum.length()").value(3));
    }

    @Test
    void loginRejectsIncorrectPassword() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ana","password":"incorrecta"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginRejectsIncompleteRequest() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"ana"}
                                """))
                .andExpect(status().isBadRequest());
    }
    @Test
    void registersAccountAndAllowsLogin() throws Exception {
        String credentials = """
                {"username":"laura","password":"registro-123","role":"USER"}
                """;
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("laura"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());
        mvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"laura","password":"registro-123"}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isConflict());
    }

    @Test
    void registrationRejectsShortPasswordsAndPasswordsExceedingBcryptByteLimit() throws Exception {
        for (String password : new String[]{"corta", "á".repeat(37)}) {
            mvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.createObjectNode().put("username", "lina")
                                    .put("password", password).toString()))
                    .andExpect(status().isBadRequest());
        }
    }

    @Test
    void registrationDefaultsToUserAndRejectsUnknownRole() throws Exception {
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"sara","password":"registro-123","role":"MANAGER"}
                """))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON).content("""
                {"username":"sara","password":"registro-123"}
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"));
    }

    @Test
    void registrationAcceptsAdminAndDeveloperInLowercase() throws Exception {
        for (String role : new String[]{"admin", "developer"}) {
            mvc.perform(post("/api/v1/auth/register").contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.createObjectNode().put("username", role)
                                    .put("password", "registro-123").put("role", role).toString()))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.role").value(role.toUpperCase(java.util.Locale.ROOT)));
        }
    }

}
