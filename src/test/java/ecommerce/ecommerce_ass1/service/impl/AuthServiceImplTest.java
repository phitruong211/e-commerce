package ecommerce.ecommerce_ass1.service.impl;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.common.security.JwtProperties;
import ecommerce.ecommerce_ass1.common.security.JwtService;
import ecommerce.ecommerce_ass1.common.security.RefreshTokenRedis;
import ecommerce.ecommerce_ass1.model.dto.LoginRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.LoginResponseDTO;
import ecommerce.ecommerce_ass1.model.entity.UserEntity;
import ecommerce.ecommerce_ass1.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    UserRepository userRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    JwtService jwtService;

    @Mock
    JwtProperties jwtProperties;

    @Mock
    RefreshTokenRedis refreshTokenRedis;

    @InjectMocks
    AuthServiceImpl authService;

    // ================= LOGIN =================

    @Test
    void login_success() {
        LoginRequestDTO request = new LoginRequestDTO("0123456789", "123456");

        UserEntity user = UserEntity.builder()
                .id(UUID.randomUUID())
                .phone("0123456789")
                .password("hashed")
                .status(true)
                .build();

        when(userRepository.findByPhoneAndStatusTrue(request.phone()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("123456", "hashed"))
                .thenReturn(true);
        when(jwtService.generateAccessToken(user))
                .thenReturn("access-token");
        when(jwtService.generateRefreshToken(eq(user), anyString()))
                .thenReturn("refresh-token");
        when(jwtProperties.refreshTokenExpDays()).thenReturn(7L);
        when(jwtProperties.accessTokenExpMinutes()).thenReturn(15L);

        LoginResponseDTO response = authService.login(request);

        assertNotNull(response);
        assertEquals("access-token", response.accessToken());
        assertEquals("refresh-token", response.refreshToken());
        assertEquals(900L, response.expiresIn());

        verify(refreshTokenRedis).store(anyString(), eq(user.getId().toString()), any(Duration.class));
    }

    @Test
    void login_userNotFound_throwException() {
        LoginRequestDTO request = new LoginRequestDTO("0999999999", "123456");

        when(userRepository.findByPhoneAndStatusTrue(request.phone()))
                .thenReturn(Optional.empty());

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(request));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }

    @Test
    void login_wrongPassword_throwException() {
        LoginRequestDTO request = new LoginRequestDTO("0123456789", "wrong");

        UserEntity user = UserEntity.builder()
                .phone("0123456789")
                .password("hashed")
                .status(true)
                .build();

        when(userRepository.findByPhoneAndStatusTrue(request.phone()))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed"))
                .thenReturn(false);

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.login(request));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    // ================= REFRESH =================

    @Test
    void refresh_success() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("old-jti");
        when(claims.get("uid", String.class)).thenReturn("user-id");
        when(claims.getSubject()).thenReturn("0123456789");

        when(refreshTokenRedis.getUserIdByJti("old-jti"))
                .thenReturn(Optional.of("user-id"));

        UserEntity user = UserEntity.builder()
                .id(UUID.randomUUID())
                .phone("0123456789")
                .status(true)
                .build();

        when(userRepository.findByPhoneAndStatusTrue("0123456789"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateAccessToken(user))
                .thenReturn("new-access");
        when(jwtService.generateRefreshToken(eq(user), anyString()))
                .thenReturn("new-refresh");
        when(jwtProperties.refreshTokenExpDays()).thenReturn(7L);
        when(jwtProperties.accessTokenExpMinutes()).thenReturn(15L);

        LoginResponseDTO response = authService.refresh("refresh-token");

        assertEquals("new-access", response.accessToken());
        assertEquals("new-refresh", response.refreshToken());
        assertEquals(900L, response.expiresIn());

        verify(refreshTokenRedis).revoke("old-jti");
        verify(refreshTokenRedis).store(anyString(), anyString(), any(Duration.class));
    }

    @Test
    void refresh_invalidToken_throwException() {
        when(jwtService.parseClaims("bad-token"))
                .thenThrow(new JwtException("invalid"));

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("bad-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_wrongTokenType_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("access-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("access"); // Not "refresh"

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("access-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_missingJti_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn(null); // Missing jti
        when(claims.get("uid", String.class)).thenReturn("user-id");
        when(claims.getSubject()).thenReturn("0123456789");

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_missingUid_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("jti-123");
        when(claims.get("uid", String.class)).thenReturn(null); // Missing uid
        when(claims.getSubject()).thenReturn("0123456789");

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_missingPhone_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("jti-123");
        when(claims.get("uid", String.class)).thenReturn("user-id");
        when(claims.getSubject()).thenReturn(null); // Missing phone

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_jtiNotFoundInRedis_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("old-jti");
        when(claims.get("uid", String.class)).thenReturn("user-id");
        when(claims.getSubject()).thenReturn("0123456789");

        when(refreshTokenRedis.getUserIdByJti("old-jti"))
                .thenReturn(Optional.empty()); // JTI not in Redis (revoked or expired)

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_userIdMismatch_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("old-jti");
        when(claims.get("uid", String.class)).thenReturn("user-id-A");
        when(claims.getSubject()).thenReturn("0123456789");

        when(refreshTokenRedis.getUserIdByJti("old-jti"))
                .thenReturn(Optional.of("user-id-B")); // Different user ID

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    @Test
    void refresh_userNotFound_throwException() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.getId()).thenReturn("old-jti");
        when(claims.get("uid", String.class)).thenReturn("user-id");
        when(claims.getSubject()).thenReturn("0123456789");

        when(refreshTokenRedis.getUserIdByJti("old-jti"))
                .thenReturn(Optional.of("user-id"));

        when(userRepository.findByPhoneAndStatusTrue("0123456789"))
                .thenReturn(Optional.empty()); // User not found or inactive

        ApiException ex = assertThrows(ApiException.class,
                () -> authService.refresh("refresh-token"));

        assertEquals(ErrorCode.INVALID_INFO, ex.getErrorCode());
    }

    // ================= LOGOUT =================

    @Test
    void logout_success() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.get("uid", String.class)).thenReturn("user-id-123");

        authService.logout("refresh-token");

        verify(refreshTokenRedis).revokeAllTokens("user-id-123");
    }

    @Test
    void logout_expiredToken_stillRevokes() {
        // Simulate expired JWT with claims still available
        Claims expiredClaims = mock(Claims.class);
        when(expiredClaims.get("uid", String.class)).thenReturn("user-id-456");

        ExpiredJwtException expiredException = mock(ExpiredJwtException.class);
        when(expiredException.getClaims()).thenReturn(expiredClaims);

        when(jwtService.parseClaims("expired-token"))
                .thenThrow(expiredException);

        authService.logout("expired-token");

        verify(refreshTokenRedis).revokeAllTokens("user-id-456");
    }

    @Test
    void logout_expiredTokenWithoutUid_noRevoke() {
        // Expired token but no uid in claims
        Claims expiredClaims = mock(Claims.class);
        when(expiredClaims.get("uid", String.class)).thenReturn(null);

        ExpiredJwtException expiredException = mock(ExpiredJwtException.class);
        when(expiredException.getClaims()).thenReturn(expiredClaims);

        when(jwtService.parseClaims("expired-token"))
                .thenThrow(expiredException);

        authService.logout("expired-token");

        verify(refreshTokenRedis, never()).revokeAllTokens(anyString());
    }

    @Test
    void logout_invalidToken_noException() {
        when(jwtService.parseClaims("bad-token"))
                .thenThrow(new JwtException("invalid"));

        assertDoesNotThrow(() -> authService.logout("bad-token"));
        verify(refreshTokenRedis, never()).revokeAllTokens(anyString());
    }

    @Test
    void logout_wrongTokenType_noRevoke() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("access-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("access"); // Not refresh
        when(claims.get("uid", String.class)).thenReturn("user-id");

        authService.logout("access-token");

        verify(refreshTokenRedis, never()).revokeAllTokens(anyString());
    }

    @Test
    void logout_missingUid_noRevoke() {
        Claims claims = mock(Claims.class);

        when(jwtService.parseClaims("refresh-token")).thenReturn(claims);
        when(claims.get("typ", String.class)).thenReturn("refresh");
        when(claims.get("uid", String.class)).thenReturn(null); // Missing uid

        authService.logout("refresh-token");

        verify(refreshTokenRedis, never()).revokeAllTokens(anyString());
    }
}

