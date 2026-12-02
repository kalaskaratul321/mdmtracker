package com.mdmtracker.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

/**
 * Checks the published contract and, with {@code -Dopenapi.out=<path>}, writes it to disk
 * so the web console can regenerate its typed client ({@code npm run api:generate}).
 */
class OpenApiSpecTest extends IntegrationTest {

    @Test
    void publishesTheContract() throws Exception {
        String spec = mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/devices']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/commands/{id}/approve']").exists())
                .andExpect(jsonPath("$.components.schemas.CommandDto.properties.state.enum[0]").value("Awaiting approval"))
                .andReturn().getResponse().getContentAsString();
        String out = System.getProperty("openapi.out");
        if (out != null) {
            Files.writeString(Path.of(out), spec);
        }
    }
}
