package com.hmdp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// 只加载 Redis 相关配置，测试时无需连接 MySQL。
@SpringBootTest(classes = RedisAutoConfiguration.class)
class RedisTest {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void shouldReadBackValueWithExpiration() {
        // 每次使用独立的键，避免覆盖已有数据。
        String key = "test:hmdp:" + UUID.randomUUID();
        String value = "黑马点评123";
        try {
            stringRedisTemplate.opsForValue().set(key, value, 5, TimeUnit.MINUTES);
            assertEquals(value, stringRedisTemplate.opsForValue().get(key));

            Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
            assertTrue(ttl != null && ttl > 0 && ttl <= 300, "剩余有效期应在 1 到 300 秒之间");
        } finally {
            // 即使断言失败，也清理本次测试写入的数据。
            stringRedisTemplate.delete(key);
        }
    }
}
