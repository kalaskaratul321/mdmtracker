package com.mdmtracker.api.user;

import com.mdmtracker.api.security.MdmPrincipal;
import com.mdmtracker.api.security.Roles;
import com.mdmtracker.api.web.NotProvisionedException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Users")
public class UserController {

    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/me")
    @Operation(operationId = "getMe", summary = "The signed-in user, role and tenant; 403 NOT_PROVISIONED if unknown")
    public MeDto me(@AuthenticationPrincipal MdmPrincipal me) {
        if (me == null) {
            throw new NotProvisionedException();
        }
        return users.me(me);
    }

    @GetMapping("/users")
    @PreAuthorize(Roles.MANAGE)
    @Operation(operationId = "listUsers")
    public List<UserDto> list(@AuthenticationPrincipal MdmPrincipal me) {
        return users.list(me);
    }

    @PostMapping("/users")
    @PreAuthorize(Roles.MANAGE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(operationId = "createUser", summary = "Provision a user in the caller's tenant")
    public UserDto create(@AuthenticationPrincipal MdmPrincipal me, @Valid @RequestBody CreateUserRequest request) {
        return users.create(me, request);
    }

    @PutMapping("/users/{id}/role")
    @PreAuthorize(Roles.OWNER)
    @Operation(operationId = "changeUserRole", summary = "Change a user's role (owner only)")
    public UserDto changeRole(@AuthenticationPrincipal MdmPrincipal me, @PathVariable UUID id,
                              @Valid @RequestBody ChangeRoleRequest request) {
        return users.changeRole(me, id, request.role());
    }
}
