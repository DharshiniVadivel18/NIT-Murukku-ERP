package com.nitc.murukku.auth.controller;

import com.nitc.murukku.auth.dto.ChangePasswordRequest;
import com.nitc.murukku.auth.dto.UserCreateRequest;
import com.nitc.murukku.auth.dto.UserResponse;
import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.auth.service.AuthService;
import com.nitc.murukku.common.pagination.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "User administration and profile")
public class UserController {
    private final AuthService authService;

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FACTORY_ADMIN')")
    @Operation(summary = "List all users with pagination")
    public ResponseEntity<PageResponse<UserResponse>> listUsers(Pageable pageable) {
        return ResponseEntity.ok(authService.listUsers(pageable));
    }

    @PostMapping
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "Create a new user")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest req,
                                                  @AuthenticationPrincipal User actor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.createUser(req, actor.getId()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "Deactivate user")
    public ResponseEntity<Void> deactivateUser(@PathVariable Long id, @AuthenticationPrincipal User actor) {
        authService.deactivateUser(id, actor.getId());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/password")
    @Operation(summary = "Change own password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest req,
                                               @AuthenticationPrincipal User user) {
        authService.changePassword(user.getId(), req);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user info")
    public ResponseEntity<UserResponse> getMe(@AuthenticationPrincipal User user) {
        return ResponseEntity.ok(authService.getCurrentUser(user.getUsername()));
    }
}
