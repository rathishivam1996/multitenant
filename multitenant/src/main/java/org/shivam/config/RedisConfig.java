package org.shivam.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateSerializer;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.shivam.config.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisPassword;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Configuration
@EnableCaching
@Slf4j
public class RedisConfig {

    @Value("${spring.redis.host}")
    private String redisHost;

    @Value("${spring.redis.port}")
    private int redisPort;

    @Value("${spring.redis.password}")
    private String redisPassword;

    @Value("${spring.redis.username}")
    private String redisUsername;

    @Value("${spring.redis.ssl}")
    private boolean redisSsl;

    @Value("${spring.redis.database}")
    private int redisDatabase;

    @Value("${spring.redis.timeout}")
    private Duration redisTimeout;

    @Value("${spring.redis.lettuce.pool.max-active}")
    private int maxActive;

    @Value("${spring.redis.lettuce.pool.max-idle}")
    private int maxIdle;

    @Value("${spring.redis.lettuce.pool.min-idle}")
    private int minIdle;

    @Value("${spring.redis.lettuce.pool.max-wait}")
    private Duration maxWait;

    @Value("${spring.cache.redis.time-to-live}")
    private long cacheTimeToLive;

    @Value("${spring.cache.redis.cache-null-values:false}")
    private boolean cacheNullValues;

    /**
     * Redis Connection Factory using Lettuce and pool configuration.
     */
    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        RedisStandaloneConfiguration redisConfig = new RedisStandaloneConfiguration();
        redisConfig.setHostName(redisHost);
        redisConfig.setPort(redisPort);
//        redisConfig.setDatabase(redisDatabase);

//        if (StringUtils.hasText(redisUsername)) {
//            redisConfig.setUsername(redisUsername);
//        }

        if (StringUtils.hasText(redisPassword)) {
            redisConfig.setPassword(RedisPassword.of(redisPassword));
        }

        GenericObjectPoolConfig<?> poolConfig = new GenericObjectPoolConfig<>();
        poolConfig.setMaxTotal(maxActive);
        poolConfig.setMaxIdle(maxIdle);
        poolConfig.setMinIdle(minIdle);
        poolConfig.setMaxWait(maxWait);

        LettuceClientConfiguration.LettuceClientConfigurationBuilder clientConfigBuilder = LettucePoolingClientConfiguration.builder()
                .poolConfig(poolConfig)
                .commandTimeout(redisTimeout);

//        if (redisSsl) {
//            clientConfigBuilder.useSsl();
//        }

        return new LettuceConnectionFactory(redisConfig, clientConfigBuilder.build());
    }

    private ObjectMapper redisJacksonObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        BasicPolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType("com.shivam.redis.dto")
                .allowIfBaseType("com.shivam.redis.model")
                .allowIfBaseType("java.util") // Standard Java utilities

                // **Crucially, keep these subtype allowances**
                .allowIfSubTypeIsArray()
                .allowIfSubType("com.shivam.redis.dto")
                .allowIfSubType("com.shivam.redis.model")
                .allowIfSubType("java.util")
                .build();

        objectMapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);
        JavaTimeModule javaTimeModule = new JavaTimeModule();
        javaTimeModule.addSerializer(LocalDate.class, new LocalDateSerializer(DateTimeFormatter.ISO_DATE));
        objectMapper.registerModule(javaTimeModule);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.enable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return objectMapper;
    }

    @Bean
    public Jackson2JsonRedisSerializer<Object> jsonSerializer() {
        ObjectMapper redisObjectMapper = redisJacksonObjectMapper();
        return new Jackson2JsonRedisSerializer<>(redisObjectMapper, Object.class);
    }

    @Bean
    public StringRedisSerializer stringSerializer() {
        return new StringRedisSerializer();
    }

    @Bean
    public SafeRedisSerializer safeRedisSerializer(Jackson2JsonRedisSerializer<Object> jsonSerializer) {
        return new SafeRedisSerializer(jsonSerializer);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory,
                                                       SafeRedisSerializer safeRedisSerializer,
                                                       StringRedisSerializer stringSerializer) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(redisConnectionFactory);

        // Set serializers
        template.setKeySerializer(stringSerializer);
        template.setValueSerializer(safeRedisSerializer);
        template.setHashKeySerializer(stringSerializer);
        template.setHashValueSerializer(safeRedisSerializer);

        // Initialize template explicitly for safety
        template.afterPropertiesSet();

        return template;
    }

    /**
     * Redis Cache Manager for Spring Cache abstraction
     */
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory,
                                          SafeRedisSerializer safeRedisSerializer) {
        RedisCacheConfiguration cacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMillis(cacheTimeToLive))
                .serializeKeysWith(
                        RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(safeRedisSerializer))
                .computePrefixWith(cacheName -> {
                    String tenantId = TenantContext.getCurrentTenantId();
                    tenantId = (tenantId != null) ? tenantId : "default";
                    return tenantId + ":" + cacheName + ":";
                });

        // Handle null values configuration
        if (!cacheNullValues) {
            cacheConfiguration = cacheConfiguration.disableCachingNullValues();
        }

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(cacheConfiguration)
                .transactionAware()
                .build();
    }
}

/*
@Bean
public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory,
                                      SafeRedisSerializer safeRedisSerializer) {
    RedisCacheConfiguration cacheConfiguration = RedisCacheConfiguration.defaultCacheConfig()
            .entryTtl(Duration.ofMillis(cacheTimeToLive))
            .disableCachingNullValues()
            .serializeKeysWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            .serializeValuesWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(safeRedisSerializer));

    // Create cache configurations for specific caches with different TTL if needed
    Map<String, RedisCacheConfiguration> cacheConfigurations = new HashMap<>();
    cacheConfigurations.put("businessUnitMaster", cacheConfiguration);
    // Add more specific cache configurations as needed
    // cacheConfigurations.put("anotherCache", cacheConfiguration.entryTtl(Duration.ofMinutes(10)));

    return RedisCacheManager.builder(redisConnectionFactory)
            .cacheDefaults(cacheConfiguration)
            .withInitialCacheConfigurations(cacheConfigurations)
            .transactionAware()
            .build();
}
*/

/*
// spring boot auto-configures this.
@Bean
public RedisTemplate<String, String> stringRedisTemplate(RedisConnectionFactory redisConnectionFactory,
                                                         StringRedisSerializer stringSerializer) {
    RedisTemplate<String, String> template = new RedisTemplate<>();
    template.setConnectionFactory(redisConnectionFactory);

    // Use string serializer for all operations
    template.setKeySerializer(stringSerializer);
    template.setValueSerializer(stringSerializer);
    template.setHashKeySerializer(stringSerializer);
    template.setHashValueSerializer(stringSerializer);

    // Initialize template
    template.afterPropertiesSet();

    return template;
}*/
