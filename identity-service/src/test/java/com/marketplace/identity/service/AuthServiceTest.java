package com.marketplace.identity.service;

import com.marketplace.common.exception.UnauthorizedException;
import com.marketplace.identity.dto.LoginRequest;
import com.marketplace.identity.entity.Role;
import com.marketplace.identity.entity.User;
import com.marketplace.identity.repository.RefreshTokenRepository;
import com.marketplace.identity.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.EnumSet;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private com.marketplace.common.security.JwtTokenProvider jwtTokenProvider;

    @Mock
    private org.springframework.security.authentication.AuthenticationManager authenticationManager;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    private User user(String email, String hash, boolean active, Instant lockedUntil) {
        return User.builder()
                .id(UUID.fromString("33333333-3333-3333-3333-333333333333"))
                .email(email)
                .passwordHash(hash)
                .roles(EnumSet.of(Role.CUSTOMER))
                .isActive(active)
                .lockedUntil(lockedUntil)
                .failedLoginAttempts(0)
                .build();
    }

    @Test
    void login_unknownEmail_throwsUnauthorized() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        LoginRequest req = LoginRequest.builder().email("Nobody@Example.com").password("x").build();

        assertThatThrownBy(() -> authService.login(req, mock(HttpServletRequest.class)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid credentials");

        verify(passwordEncoder, never()).matches(any(), any());
    }

    @Test
    void login_badPassword_throwsUnauthorizedAndRecordsFailure() {
        User u = user("customer1@marketplace.com", "hash", true, null);
        when(userRepository.findByEmail("customer1@marketplace.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("WrongPass", "hash")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        LoginRequest req = LoginRequest.builder().email("customer1@marketplace.com").password("WrongPass").build();

        assertThatThrownBy(() -> authService.login(req, mock(HttpServletRequest.class)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid credentials");

        verify(userRepository).save(u);
    }

    @Test
    void login_lockedAccount_throwsUnauthorized() {
        User u = user("customer1@marketplace.com", "hash", true, Instant.now().plusSeconds(3600));
        when(userRepository.findByEmail("customer1@marketplace.com")).thenReturn(Optional.of(u));

        LoginRequest req = LoginRequest.builder().email("customer1@marketplace.com").password("any").build();

        assertThatThrownBy(() -> authService.login(req, mock(HttpServletRequest.class)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Account temporarily locked. Try again later.");
    }

    @Test
    void login_inactiveAccount_throwsUnauthorized() {
        User u = user("customer1@marketplace.com", "hash", false, null);
        when(userRepository.findByEmail("customer1@marketplace.com")).thenReturn(Optional.of(u));
        when(passwordEncoder.matches("Seller@123", "hash")).thenReturn(true);

        LoginRequest req = LoginRequest.builder().email("customer1@marketplace.com").password("Seller@123").build();

        assertThatThrownBy(() -> authService.login(req, mock(HttpServletRequest.class)))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Account deactivated");
    }
}