package com.mdmtracker.api;

import com.mdmtracker.api.security.Role;
import com.mdmtracker.api.tenant.Tenant;
import com.mdmtracker.api.tenant.TenantRepository;
import com.mdmtracker.api.user.AppUser;
import com.mdmtracker.api.user.AppUserRepository;
import java.time.Instant;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Full-stack tests against real PostgreSQL (Flyway migrations, triggers, security filter
 * chain and the real JWT→tenant converter). Uses Testcontainers, or the database in
 * {@code MDM_TEST_DB_URL} when Docker is not available.
 *
 * Bearer tokens in tests are base64url {@code "<subject>|<email>|<emailVerified>"}; the test
 * {@link JwtDecoder} turns them into a {@link Jwt} so the production converter runs.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(IntegrationTest.TestJwt.class)
public abstract class IntegrationTest {

    private static final String EXTERNAL_DB = System.getenv("MDM_TEST_DB_URL");
    private static PostgreSQLContainer<?> postgres;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        if (EXTERNAL_DB != null) {
            registry.add("spring.datasource.url", () -> EXTERNAL_DB);
            registry.add("spring.datasource.username", () -> System.getenv().getOrDefault("MDM_TEST_DB_USER", "postgres"));
            registry.add("spring.datasource.password", () -> System.getenv().getOrDefault("MDM_TEST_DB_PASSWORD", ""));
            return;
        }
        if (postgres == null) {
            postgres = new PostgreSQLContainer<>("postgres:16-alpine");
            postgres.start();
        }
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired protected MockMvc mvc;
    @Autowired protected JdbcTemplate jdbc;
    @Autowired protected TenantRepository tenants;
    @Autowired protected AppUserRepository users;

    protected Tenant acme;
    protected Tenant globex;

    @BeforeEach
    void resetDatabase() {
        jdbc.execute("TRUNCATE audit_event, device_command, policy, device, tracker_item, app_user, tenant CASCADE");
        acme = tenants.save(new Tenant("Acme"));
        globex = tenants.save(new Tenant("Globex"));
    }

    protected AppUser user(Tenant tenant, String email, Role role) {
        return users.save(new AppUser(tenant.getId(), email, email, role));
    }

    /** A token for a provisioned user whose subject is bound on first use via verified email. */
    protected static String token(AppUser user) {
        return token("sub-" + user.getEmail(), user.getEmail(), true);
    }

    /** Base64url so the value passes Spring's bearer-token syntax check. */
    protected static String token(String subject, String email, boolean emailVerified) {
        String raw = subject + "|" + email + "|" + emailVerified;
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes());
    }

    protected static <T extends MockHttpServletRequestBuilder> T as(T request, AppUser user) {
        request.header("Authorization", "Bearer " + token(user));
        return request;
    }

    @TestConfiguration
    static class TestJwt {

        @Bean
        JwtDecoder jwtDecoder() {
            return value -> {
                String[] parts;
                try {
                    parts = new String(java.util.Base64.getUrlDecoder().decode(value)).split("\\|");
                } catch (IllegalArgumentException e) {
                    throw new BadJwtException("bad test token");
                }
                if (parts.length != 3) {
                    throw new BadJwtException("bad test token");
                }
                return new Jwt(value, Instant.now(), Instant.now().plusSeconds(300), Map.of("alg", "none"),
                        Map.of("sub", parts[0], "email", parts[1], "email_verified", Boolean.parseBoolean(parts[2])));
            };
        }
    }
}
