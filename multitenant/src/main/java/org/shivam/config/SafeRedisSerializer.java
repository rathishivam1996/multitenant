package org.shivam.config;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.type.SerializationException;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.lang.Nullable;

import java.nio.charset.StandardCharsets;

@Slf4j
public class SafeRedisSerializer implements RedisSerializer<Object> {

    private final RedisSerializer<Object> serializer;

    public SafeRedisSerializer(RedisSerializer<Object> serializer) {
        this.serializer = serializer;
    }

    @Override
    public byte[] serialize(@Nullable Object value) throws SerializationException {
        try {
            return serializer.serialize(value);
        } catch (Exception e) {
            log.error("Serialization error for object of type: {}",
                    (value != null ? value.getClass().getName() : "null"), e);
            throw new SerializationException("Failed to serialize object to Redis", e);
        }
    }

    @Override
    public Object deserialize(@Nullable byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            return serializer.deserialize(bytes);
        } catch (Exception e) {
            log.error("Deserialization error from Redis data: {}", new String(bytes, StandardCharsets.UTF_8), e);
            throw new SerializationException("Failed to deserialize object from Redis", e);
        }
    }
}