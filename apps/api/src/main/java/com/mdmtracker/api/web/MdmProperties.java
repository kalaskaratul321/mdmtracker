package com.mdmtracker.api.web;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties(prefix = "mdm")
public record MdmProperties(
        @DefaultValue Cors cors,
        @DefaultValue Bootstrap bootstrap,
        @DefaultValue Commands commands) {

    public record Cors(@DefaultValue("http://localhost:3000") List<String> allowedOrigins) {
    }

    /**
     * Creates the first tenant and its owner on an empty database, because signup is
     * closed and there is no other way to get the first account in.
     */
    public record Bootstrap(String tenantName, String ownerEmail, String ownerName) {
    }

    /**
     * {@code requireIndependentApprover}: when true, the user who requested a high-risk
     * command cannot approve it. Off by default to match the prototype behaviour.
     */
    public record Commands(@DefaultValue("false") boolean requireIndependentApprover) {
    }
}
