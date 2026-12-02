package com.mdmtracker.api.policy;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Creates a draft. With {@code sourcePolicyId} the draft is the next version of that
 * policy (version = source + 1); the server decides status and version, not the client.
 */
public record CreatePolicyRequest(@NotNull @Valid PolicyDetails details, UUID sourcePolicyId) {
}
