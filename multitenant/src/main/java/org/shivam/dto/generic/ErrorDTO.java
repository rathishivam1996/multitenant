package org.shivam.dto.generic;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ErrorDTO {
    private final String field;
    private final String message;
    private final String code;

    public static ErrorDTO of(String message) {
        return ErrorDTO.builder()
                .message(message)
                .build();
    }

    public static ErrorDTO of(String field, String message) {
        return ErrorDTO.builder()
                .field(field)
                .message(message)
                .build();
    }

    public static ErrorDTO of(String field, String message, String code) {
        return ErrorDTO.builder()
                .field(field)
                .message(message)
                .code(code)
                .build();
    }
}
