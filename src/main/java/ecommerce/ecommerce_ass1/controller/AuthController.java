package ecommerce.ecommerce_ass1.controller;

import ecommerce.ecommerce_ass1.common.exception.ApiException;
import ecommerce.ecommerce_ass1.common.exception.ErrorCode;
import ecommerce.ecommerce_ass1.common.response.ApiResponse;
import ecommerce.ecommerce_ass1.common.security.JwtProperties;
import ecommerce.ecommerce_ass1.model.dto.LoginRequestDTO;
import ecommerce.ecommerce_ass1.model.dto.LoginResponseDTO;
import ecommerce.ecommerce_ass1.model.dto.UserRequestDTO;
import ecommerce.ecommerce_ass1.service.AuthService;
import ecommerce.ecommerce_ass1.service.UserService;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private static final String REFRESH_COOKIE = "refresh_token";
    private static final String ACCESS_COOKIE = "access_token";

    private final AuthService authService;

    private final JwtProperties jwtProperties;

    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(HttpServletRequest request,
                                                               @RequestBody @Valid LoginRequestDTO body) {
        LoginResponseDTO tokens = authService.login(body);

        ResponseCookie atCookie = ResponseCookie.from(ACCESS_COOKIE, tokens.accessToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(jwtProperties.accessTokenExpMinutes()))
                .build();

        ResponseCookie rtCookie = ResponseCookie.from(REFRESH_COOKIE, tokens.refreshToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofDays(jwtProperties.refreshTokenExpDays()))
                .build();


        LoginResponseDTO result = new LoginResponseDTO(tokens.accessToken(), tokens.refreshToken(), tokens.expiresIn());

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, atCookie.toString())
                .header(HttpHeaders.SET_COOKIE, rtCookie.toString())
                .body(ApiResponse.<LoginResponseDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Login success")
                        .result(result)
                        .timestamp(Instant.now())
                        .path(request.getRequestURI())
                        .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            HttpServletRequest request,
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            authService.logout(refreshToken);
        }

        ResponseCookie clearAtCookie = ResponseCookie.from(ACCESS_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(0)
                .build();

        ResponseCookie clearRtCookie = ResponseCookie.from(REFRESH_COOKIE, "")
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(0)
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearAtCookie.toString())
                .header(HttpHeaders.SET_COOKIE, clearRtCookie.toString())
                .body(ApiResponse.<Void>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Logout success")
                        .result(null)
                        .timestamp(Instant.now())
                        .path(request.getRequestURI())
                        .build());
    }

    @GetMapping("/test")
    public String test() {
        return "OK";
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> refresh(
            HttpServletRequest request,
            @CookieValue(name = REFRESH_COOKIE, required = false) String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new ApiException(ErrorCode.UNAUTHENTICATED);
        }

        LoginResponseDTO tokens = authService.refresh(refreshToken);

        ResponseCookie atCookie = ResponseCookie.from(ACCESS_COOKIE, tokens.accessToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofMinutes(jwtProperties.accessTokenExpMinutes()))
                .build();

        ResponseCookie rtCookie = ResponseCookie.from(REFRESH_COOKIE, tokens.refreshToken())
                .httpOnly(true)
                .secure(false)
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ofDays(jwtProperties.refreshTokenExpDays()))
                .build();

        LoginResponseDTO result = new LoginResponseDTO(tokens.accessToken(), tokens.refreshToken(), tokens.expiresIn());


        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, atCookie.toString())
                .header(HttpHeaders.SET_COOKIE, rtCookie.toString())
                .body(ApiResponse.<LoginResponseDTO>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Refresh success")
                        .result(result)
                        .timestamp(Instant.now())
                        .path(request.getRequestURI())
                        .build());
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(
            HttpServletRequest request,
            @RequestBody @Valid UserRequestDTO body) {
        userService.register(body);

        return ResponseEntity.ok(
                ApiResponse.<Void>builder()
                        .code(ErrorCode.SUCCESS.getCode())
                        .message("Register success")
                        .result(null)
                        .timestamp(Instant.now())
                        .path(request.getRequestURI())
                        .build());
    }

}
