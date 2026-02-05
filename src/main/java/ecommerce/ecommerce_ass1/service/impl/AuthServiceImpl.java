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
import ecommerce.ecommerce_ass1.service.AuthService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final RefreshTokenRedis refreshTokenRedis;

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) {

        UserEntity user = userRepository
                .findByPhoneAndStatusTrue(request.phone())
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_INFO));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new ApiException(ErrorCode.INVALID_INFO);
        }

        String accessToken = jwtService.generateAccessToken(user);

        String jti = UUID.randomUUID().toString();
        String refreshToken = jwtService.generateRefreshToken(user, jti);

        Duration refreshTokenTtl = Duration.ofDays(jwtProperties.refreshTokenExpDays());
        refreshTokenRedis.store(jti, user.getId().toString(), refreshTokenTtl);

        long expiresInSeconds = jwtProperties.accessTokenExpMinutes() * 60L;

        return new LoginResponseDTO(accessToken, refreshToken, expiresInSeconds);
    }

    @Override
    public LoginResponseDTO refresh(String refreshToken) {
        Claims claims;
        try {
            claims = jwtService.parseClaims(refreshToken);
        } catch (JwtException | IllegalArgumentException e) {
            throw new ApiException(ErrorCode.INVALID_INFO);
        }

        String typ = claims.get("typ", String.class);
        if (!"refresh".equals(typ)) {
            throw new ApiException(ErrorCode.INVALID_INFO);
        }

        String oldJti = claims.getId();
        String uid = claims.get("uid", String.class);
        String phone = claims.getSubject();

        if (oldJti == null || uid == null || phone == null) {
            throw new ApiException(ErrorCode.INVALID_INFO);
        }

        String userIdInRedis = refreshTokenRedis.getUserIdByJti(oldJti)
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_INFO));

        if (!uid.equals(userIdInRedis)) {
            throw new ApiException(ErrorCode.INVALID_INFO);
        }

        UserEntity user = userRepository.findByPhoneAndStatusTrue(phone)
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_INFO));

        refreshTokenRedis.revoke(oldJti);

        String newJti = UUID.randomUUID().toString();
        String newRefreshToken = jwtService.generateRefreshToken(user, newJti);

        Duration refreshTtl = Duration.ofDays(jwtProperties.refreshTokenExpDays());
        refreshTokenRedis.store(newJti, user.getId().toString(), refreshTtl);

        String newAccessToken = jwtService.generateAccessToken(user);
        long expiresInSeconds = jwtProperties.accessTokenExpMinutes() * 60L;

        return new LoginResponseDTO(newAccessToken, newRefreshToken, expiresInSeconds);
    }

    @Override
    public void logout(String refreshToken) {
        try {
            Claims claims = jwtService.parseClaims(refreshToken);

           if(!"refresh".equals(claims.get("typ", String.class))) {
               return;
           }

            String jti = claims.getId();
            if (jti != null) {
                refreshTokenRedis.revoke(jti);
            }
        } catch (ExpiredJwtException e) {
            Claims claims = e.getClaims();
            if(claims != null) {
                String jti = claims.getId();
                if (jti != null) {
                    refreshTokenRedis.revoke(jti);
                }
            }
        } catch (JwtException | IllegalArgumentException ignored) {
        }
    }
}