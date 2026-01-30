package org.shivam.converter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.Map;

/**
 * Converts a Map<String, String> to and from a JSON string for database storage.
 */
@Slf4j
@Converter
public class JpaJsonMapConverter implements AttributeConverter<Map<String, String>, String> {

    private static final TypeReference<Map<String, String>> MAP_STRING_STRING_TYPE = new TypeReference<>() {
    };
    private final ObjectMapper objectMapper;

    @Autowired
    public JpaJsonMapConverter() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String convertToDatabaseColumn(Map<String, String> map) {
        if (map == null) return null;

        try {
            // Convert the Map to a JSON string
            return objectMapper.writeValueAsString(map);
        } catch (JsonProcessingException e) {
            log.error("Error converting map to JSON string for database", e);
            return null;
        }
    }

    @Override
    public Map<String, String> convertToEntityAttribute(String jsonString) {
        if (jsonString == null) {
            return null;
        }
        try {
            return objectMapper.readValue(jsonString, MAP_STRING_STRING_TYPE);
        } catch (IOException e) {
            log.error("Error converting JSON string from database to map", e);
            return null;
        }
    }
}
