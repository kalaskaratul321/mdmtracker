package com.mdmtracker.api.user;

import com.mdmtracker.api.security.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank @Email @Size(max = 320) String email,
        @Size(max = 160) String name,
        @NotNull Role role) {
}
