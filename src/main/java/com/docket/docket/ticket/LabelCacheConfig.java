package com.docket.docket.ticket;

import java.util.List;

import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import com.docket.docket.ticket.dtos.LabelDto;
import com.docket.docket.ticket.services.ProjectLabels;

import tools.jackson.databind.JavaType;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class LabelCacheConfig {

    @Bean
    RedisCacheManagerBuilderCustomizer projectLabelsCache(JsonMapper jsonMapper) {
        JavaType labelList = jsonMapper.getTypeFactory().constructCollectionType(List.class, LabelDto.class);
        
        var values = SerializationPair.fromSerializer(
            new JacksonJsonRedisSerializer<List<LabelDto>>(jsonMapper, labelList));
        
            return builder -> builder.withCacheConfiguration(
            ProjectLabels.CACHE_NAME, builder.cacheDefaults().serializeValuesWith(values));
    }
}
