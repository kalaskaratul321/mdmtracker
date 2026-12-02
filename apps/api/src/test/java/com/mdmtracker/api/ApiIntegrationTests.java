package com.mdmtracker.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.mdmtracker.api.security.Role;
import com.mdmtracker.api.user.AppUser;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class ApiIntegrationTests extends IntegrationTest {

    AppUser owner;
    AppUser admin;
    AppUser auditor;
    AppUser employee;
    AppUser otherAdmin;

    @BeforeEach
    void users() {
        owner = user(acme, "owner@acme.test", Role.OWNER);
        admin = user(acme, "admin@acme.test", Role.ADMIN);
        auditor = user(acme, "auditor@acme.test", Role.AUDITOR);
        employee = user(acme, "employee@acme.test", Role.EMPLOYEE);
        otherAdmin = user(globex, "admin@globex.test", Role.ADMIN);
    }

    String registerDevice(AppUser as, String name) throws Exception {
        String body = """
                {"name":"%s","model":"Pixel 9","os":"15","ownership":"Corporate","assignedUser":"Olivia","groupName":"HQ"}
                """.formatted(name);
        String json = mvc.perform(as(post("/api/v1/devices"), as).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.id");
    }

    @Nested
    class Authentication {

        @Test
        void anonymousIsRejected() throws Exception {
            mvc.perform(get("/api/v1/devices")).andExpect(status().isUnauthorized());
        }

        @Test
        void unknownIdentityIsNotProvisioned() throws Exception {
            mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token("sub-x", "stranger@evil.test", true)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("NOT_PROVISIONED"))
                    .andExpect(jsonPath("$.correlationId").isNotEmpty());
            mvc.perform(get("/api/v1/devices").header("Authorization", "Bearer " + token("sub-x", "stranger@evil.test", true)))
                    .andExpect(status().isForbidden());
        }

        @Test
        void unverifiedEmailIsNotBound() throws Exception {
            mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token("sub-a", "admin@acme.test", false)))
                    .andExpect(status().isForbidden());
            assertThat(users.findById(admin.getId()).orElseThrow().getExternalSubject()).isNull();
        }

        @Test
        void meReturnsRoleAndTenantAndBindsSubject() throws Exception {
            mvc.perform(as(get("/api/v1/me"), admin))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.role").value("admin"))
                    .andExpect(jsonPath("$.tenant").value(acme.getId().toString()))
                    .andExpect(jsonPath("$.tenantName").value("Acme"))
                    .andExpect(header().exists("X-Correlation-Id"));
            assertThat(users.findById(admin.getId()).orElseThrow().getExternalSubject()).isEqualTo("sub-admin@acme.test");
            // A different subject presenting the same email cannot take over the bound account.
            mvc.perform(get("/api/v1/me").header("Authorization", "Bearer " + token("sub-attacker", "admin@acme.test", true)))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    class TenantIsolationAndRoles {

        @Test
        void devicesAreScopedToTheCallersTenant() throws Exception {
            String acmeDevice = registerDevice(admin, "AND-0001");
            registerDevice(otherAdmin, "GLX-0001");

            mvc.perform(as(get("/api/v1/devices"), auditor))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].name").value("AND-0001"));
            mvc.perform(as(get("/api/v1/devices/" + acmeDevice), otherAdmin)).andExpect(status().isNotFound());
            mvc.perform(as(put("/api/v1/devices/" + acmeDevice), otherAdmin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"pwned\",\"model\":\"x\",\"os\":\"1\",\"ownership\":\"BYOD\"}"))
                    .andExpect(status().isNotFound());
        }

        @Test
        void tenantInRequestBodyIsIgnored() throws Exception {
            String body = """
                    {"tenant":"%s","name":"AND-9","model":"Pixel","os":"15","ownership":"BYOD"}
                    """.formatted(globex.getId());
            mvc.perform(as(post("/api/v1/devices"), admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated());
            assertThat(jdbc.queryForObject("select tenant_id from device", java.util.UUID.class)).isEqualTo(acme.getId());
        }

        @Test
        void readOnlyRolesCannotWriteAndEmployeesCannotReadTenantData() throws Exception {
            mvc.perform(as(post("/api/v1/devices"), auditor).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"A\",\"model\":\"B\",\"os\":\"15\",\"ownership\":\"Corporate\"}"))
                    .andExpect(status().isForbidden());
            mvc.perform(as(get("/api/v1/devices"), employee)).andExpect(status().isForbidden());
            mvc.perform(as(get("/api/v1/audit"), employee)).andExpect(status().isForbidden());
            mvc.perform(as(get("/api/v1/tenant"), employee)).andExpect(status().isOk());
        }

        @Test
        void onlyOwnerUpdatesTenantSettings() throws Exception {
            String body = "{\"name\":\"Acme Ltd\",\"region\":\"EU\",\"quota\":250}";
            mvc.perform(as(put("/api/v1/tenant"), admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isForbidden());
            mvc.perform(as(put("/api/v1/tenant"), owner).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Acme Ltd"))
                    .andExpect(jsonPath("$.quota").value(250));
        }

        @Test
        void userProvisioning() throws Exception {
            mvc.perform(as(get("/api/v1/users"), auditor)).andExpect(status().isForbidden());
            mvc.perform(as(get("/api/v1/users"), admin))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(4));
            mvc.perform(as(post("/api/v1/users"), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"new@acme.test\",\"role\":\"owner\"}"))
                    .andExpect(status().isForbidden());
            mvc.perform(as(post("/api/v1/users"), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"New@Acme.test\",\"role\":\"helpdesk\"}"))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.email").value("new@acme.test"));
            mvc.perform(as(post("/api/v1/users"), owner).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"new@acme.test\",\"role\":\"helpdesk\"}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("USER_EXISTS"));
            mvc.perform(as(put("/api/v1/users/" + owner.getId() + "/role"), owner).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\":\"admin\"}"))
                    .andExpect(status().isConflict());
        }
    }

    @Nested
    class Devices {

        @Test
        void registrationIsPendingAndAudited() throws Exception {
            String id = registerDevice(admin, "AND-0125");
            mvc.perform(as(get("/api/v1/devices/" + id), auditor))
                    .andExpect(jsonPath("$.status").value("Pending enrollment"))
                    .andExpect(jsonPath("$.policyName").value("Unassigned"))
                    .andExpect(jsonPath("$.ownership").value("Corporate"));
            mvc.perform(as(get("/api/v1/audit"), auditor))
                    .andExpect(jsonPath("$.items[0].action").value("Device registered"))
                    .andExpect(jsonPath("$.items[0].actor").value("admin@acme.test"))
                    .andExpect(jsonPath("$.items[0].target").value("AND-0125"));
        }

        @Test
        void validationErrorsUseTheEnvelope() throws Exception {
            mvc.perform(as(post("/api/v1/devices"), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"\",\"model\":\"B\",\"os\":\"15\",\"ownership\":\"Corporate\"}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                    .andExpect(jsonPath("$.fieldErrors.name").exists());
        }
    }

    @Nested
    class Policies {

        String draft(String sourceId) throws Exception {
            String body = """
                    {"details":{"name":"Corporate baseline","description":"d","ownership":"Corporate","minOs":14,
                     "requirePassword":true,"disableCamera":false},"sourcePolicyId":%s}
                    """.formatted(sourceId == null ? "null" : "\"" + sourceId + "\"");
            String json = mvc.perform(as(post("/api/v1/policies"), admin).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value("Draft"))
                    .andReturn().getResponse().getContentAsString();
            return JsonPath.read(json, "$.id");
        }

        @Test
        void publishedVersionsAreImmutable() throws Exception {
            String v1 = draft(null);
            mvc.perform(as(post("/api/v1/policies/" + v1 + "/publish"), admin))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("Published"))
                    .andExpect(jsonPath("$.version").value(1));

            mvc.perform(as(put("/api/v1/policies/" + v1), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"changed\",\"ownership\":\"BYOD\",\"minOs\":12}"))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("POLICY_IMMUTABLE"));
            mvc.perform(as(post("/api/v1/policies/" + v1 + "/publish"), admin))
                    .andExpect(status().isConflict());

            // Database backstop, even if a future code path bypasses the service.
            assertThatThrownBy(() -> jdbc.update("update policy set name = 'x' where id = ?::uuid", v1))
                    .rootCause().hasMessageContaining("immutable");

            String v2 = draft(v1);
            mvc.perform(as(get("/api/v1/policies/" + v2), auditor))
                    .andExpect(jsonPath("$.version").value(2))
                    .andExpect(jsonPath("$.sourcePolicyId").value(v1));
        }

        @Test
        void draftsCanBeEdited() throws Exception {
            String id = draft(null);
            mvc.perform(as(put("/api/v1/policies/" + id), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"name\":\"Renamed\",\"ownership\":\"BYOD\",\"minOs\":13}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("Renamed"))
                    .andExpect(jsonPath("$.ownership").value("BYOD"));
        }
    }

    @Nested
    class Commands {

        String request(AppUser as, String deviceId, String action, String key) throws Exception {
            var req = as(post("/api/v1/commands"), as).contentType(MediaType.APPLICATION_JSON)
                    .content("{\"deviceId\":\"%s\",\"action\":\"%s\",\"reason\":\"Reported lost\"}".formatted(deviceId, action));
            if (key != null) {
                req.header("Idempotency-Key", key);
            }
            String json = mvc.perform(req).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            return JsonPath.read(json, "$.id");
        }

        @Test
        void highRiskCommandsNeedApproval() throws Exception {
            String device = registerDevice(admin, "AND-0104");
            String lock = request(admin, device, "Lock", null);
            String reboot = request(admin, device, "Reboot", null);

            mvc.perform(as(get("/api/v1/commands"), auditor))
                    .andExpect(jsonPath("$[?(@.id=='%s')].state".formatted(lock)).value("Awaiting approval"))
                    .andExpect(jsonPath("$[?(@.id=='%s')].state".formatted(reboot)).value("Queued"))
                    .andExpect(jsonPath("$[0].deviceName").value("AND-0104"));

            mvc.perform(as(post("/api/v1/commands/" + lock + "/approve"), auditor)).andExpect(status().isForbidden());
            mvc.perform(as(post("/api/v1/commands/" + lock + "/approve"), owner))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.state").value("Queued"))
                    .andExpect(jsonPath("$.approvedBy").value(owner.getId().toString()));
            mvc.perform(as(post("/api/v1/commands/" + lock + "/approve"), owner))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("COMMAND_NOT_AWAITING_APPROVAL"));

            mvc.perform(as(get("/api/v1/audit"), auditor))
                    .andExpect(jsonPath("$.items[*].action", Matchers.hasItems("Command requested", "Command approved")));
        }

        @Test
        void idempotencyKeyReturnsTheSameCommand() throws Exception {
            String device = registerDevice(admin, "AND-0107");
            String first = request(admin, device, "Reboot", "abc-123");
            String second = request(admin, device, "Reboot", "abc-123");
            assertThat(second).isEqualTo(first);
            assertThat(jdbc.queryForObject("select count(*) from device_command", Integer.class)).isEqualTo(1);
        }

        @Test
        void cannotTargetAnotherTenantsDevice() throws Exception {
            String globexDevice = registerDevice(otherAdmin, "GLX-1");
            mvc.perform(as(post("/api/v1/commands"), admin).contentType(MediaType.APPLICATION_JSON)
                            .content("{\"deviceId\":\"%s\",\"action\":\"Lock\",\"reason\":\"x\"}".formatted(globexDevice)))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    class Audit {

        @Test
        void auditIsAppendOnly() throws Exception {
            registerDevice(admin, "AND-1");
            assertThatThrownBy(() -> jdbc.update("update audit_event set actor = 'x'")).rootCause().hasMessageContaining("append-only");
            assertThatThrownBy(() -> jdbc.update("delete from audit_event")).rootCause().hasMessageContaining("append-only");
        }

        @Test
        void cursorPaginationWalksAllEvents() throws Exception {
            for (int i = 0; i < 5; i++) {
                registerDevice(admin, "AND-" + i);
            }
            String page1 = mvc.perform(as(get("/api/v1/audit").param("limit", "3"), auditor))
                    .andExpect(jsonPath("$.items.length()").value(3))
                    .andExpect(jsonPath("$.nextCursor").isNotEmpty())
                    .andReturn().getResponse().getContentAsString();
            mvc.perform(as(get("/api/v1/audit").param("limit", "3").param("cursor", (String) JsonPath.read(page1, "$.nextCursor")), auditor))
                    .andExpect(jsonPath("$.items.length()").value(2))
                    .andExpect(jsonPath("$.nextCursor").doesNotExist());
            mvc.perform(as(get("/api/v1/audit").param("q", "and-3"), auditor))
                    .andExpect(jsonPath("$.items.length()").value(1));
        }

        @Test
        void csvExportEscapesFormulasAndIsAudited() throws Exception {
            registerDevice(admin, "=HYPERLINK(\\\"x\\\")");
            mvc.perform(as(get("/api/v1/audit/export.csv"), auditor))
                    .andExpect(status().isOk())
                    .andExpect(header().string("Content-Disposition", Matchers.containsString("admin-audit.csv")))
                    .andExpect(content().string(Matchers.containsString("\"Actor\",\"Action\",\"Target\"")))
                    .andExpect(content().string(Matchers.containsString("\"'=HYPERLINK(\"\"x\"\")\"")));
            mvc.perform(as(get("/api/v1/audit"), auditor))
                    .andExpect(jsonPath("$.items[0].action").value("Audit exported"));
        }

        @Test
        void auditIsTenantScoped() throws Exception {
            registerDevice(otherAdmin, "GLX-1");
            mvc.perform(as(get("/api/v1/audit"), auditor)).andExpect(jsonPath("$.items.length()").value(0));
        }
    }
}
