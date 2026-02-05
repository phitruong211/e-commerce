package ecommerce.ecommerce_ass1.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RefreshTokenRedis {
    private static final String PREFIX = "rt:";
    private static final String USER_INDEX_PREFIX = "user_rt:";
    private final StringRedisTemplate redis;

    public void store(String jti, String userId, Duration ttl) {
        redis.opsForValue().set(PREFIX + jti, userId, ttl);

        String indexKey = USER_INDEX_PREFIX + userId;
        redis.opsForSet().add(indexKey, jti);
        redis.expire(indexKey, ttl);
    }

    public Optional<String> getUserIdByJti(String jti) {
        return Optional.ofNullable(redis.opsForValue().get(PREFIX + jti));
    }

    public void revoke(String jti) {
        String userId = redis.opsForValue().get(PREFIX + jti);
        if (userId != null) {
            redis.delete(PREFIX + jti);
            redis.opsForSet().remove(USER_INDEX_PREFIX + userId, jti);
        }
    }

    public void revokeAllTokens(String userId) {
        String indexKey = USER_INDEX_PREFIX + userId;
        Set<String> jtis = redis.opsForSet().members(indexKey);
        if (jtis != null && !jtis.isEmpty()) {
            for (String jti : jtis) {
                redis.delete(PREFIX + jti);
            }
            redis.delete(indexKey);
        }
    }
}
