package ecommerce.ecommerce_ass1.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        long accessTokenExpMinutes,
        long refreshTokenExpDays
) {
}
