package com.nitc.murukku.auth.service;

import com.nitc.murukku.auth.dto.*;
import com.nitc.murukku.auth.entity.Role;
import com.nitc.murukku.auth.entity.User;
import com.nitc.murukku.auth.repository.RoleRepository;
import com.nitc.murukku.auth.repository.UserRepository;
import com.nitc.murukku.common.audit.AuditLogService;
import com.nitc.murukku.common.exception.AppException;
import com.nitc.murukku.common.pagination.PageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditLogService auditLogService;

    @Transactional
    public TokenResponse login(LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
            .orElseThrow(() -> AppException.badRequest("Invalid username or password"));

        if (!user.isActive()) {
            throw AppException.forbidden("User account is inactive");
        }

        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw AppException.forbidden("Account is temporarily locked due to multiple failed login attempts. Try again later.");
        }

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            int fails = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(fails);
            if (fails >= 5) {
                user.setLockedUntil(Instant.now().plus(30, ChronoUnit.MINUTES));
                auditLogService.logSync(user.getId(), "USER", user.getId(), "ACCOUNT_LOCKED", null, "Locked for 30m");
            }
            userRepository.save(user);
            auditLogService.logSync(user.getId(), "USER", user.getId(), "LOGIN_FAILED", null, "Wrong password");
            throw AppException.badRequest("Invalid username or password");
        }

        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        String access = jwtService.generateAccessToken(user, user.getId());
        String refresh = jwtService.generateRefreshToken(user);

        List<String> roles = user.getRoles().stream().map(Role::getName).toList();
        auditLogService.logSync(user.getId(), "USER", user.getId(), "LOGIN", null, "Success");

        return new TokenResponse(
            access, refresh, "Bearer", jwtService.getAccessExpiryMs(),
            user.getId(), user.getUsername(), user.getFullName(), roles
        );
    }

    @Transactional(readOnly = true)
    public TokenResponse refreshToken(RefreshRequest req) {
        String token = req.refreshToken();
        if (jwtService.isTokenExpired(token) || !jwtService.isRefreshToken(token)) {
            throw AppException.badRequest("Invalid or expired refresh token");
        }
        String username = jwtService.extractUsername(token);
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> AppException.notFound("User not found"));

        String newAccess = jwtService.generateAccessToken(user, user.getId());
        List<String> roles = user.getRoles().stream().map(Role::getName).toList();

        return new TokenResponse(
            newAccess, token, "Bearer", jwtService.getAccessExpiryMs(),
            user.getId(), user.getUsername(), user.getFullName(), roles
        );
    }

    @Transactional
    public UserResponse createUser(UserCreateRequest req, Long creatorId) {
        if (userRepository.existsByUsername(req.username())) {
            throw AppException.conflict("Username already in use");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw AppException.conflict("Email already in use");
        }

        Set<Role> roles = new HashSet<>();
        for (String roleName : req.roles()) {
            Role r = roleRepository.findByName(roleName)
                .orElseThrow(() -> AppException.notFound("Role not found: " + roleName));
            roles.add(r);
        }

        User user = User.builder()
            .username(req.username())
            .email(req.email())
            .passwordHash(passwordEncoder.encode(req.password()))
            .fullName(req.fullName())
            .roles(roles)
            .active(true)
            .build();

        User saved = userRepository.save(user);
        auditLogService.logSync(creatorId, "USER", saved.getId(), "CREATE", null, saved.getUsername());
        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> listUsers(Pageable pageable) {
        Page<UserResponse> page = userRepository.findAll(pageable).map(this::mapToResponse);
        return PageResponse.of(page);
    }

    @Transactional
    public void deactivateUser(Long userId, Long operatorId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> AppException.notFound("User not found"));
        user.setActive(false);
        userRepository.save(user);
        auditLogService.logSync(operatorId, "USER", userId, "DEACTIVATE", true, false);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> AppException.notFound("User not found"));
        if (!passwordEncoder.matches(req.oldPassword(), user.getPasswordHash())) {
            throw AppException.badRequest("Current password does not match");
        }
        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(user);
        auditLogService.logSync(userId, "USER", userId, "CHANGE_PASSWORD", null, "Password updated");
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> AppException.notFound("User not found"));
        return mapToResponse(user);
    }

    private UserResponse mapToResponse(User u) {
        return new UserResponse(
            u.getId(),
            u.getUsername(),
            u.getEmail(),
            u.getFullName(),
            u.isActive(),
            u.getRoles().stream().map(Role::getName).toList(),
            u.getCreatedAt()
        );
    }
}
