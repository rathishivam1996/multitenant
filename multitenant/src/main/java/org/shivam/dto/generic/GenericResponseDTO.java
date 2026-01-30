package org.shivam.dto.generic;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class GenericResponseDTO<T> {

    @Builder.Default
    private final HttpStatus httpStatus = HttpStatus.OK;

    @Builder.Default
    private final LocalDateTime timestamp = LocalDateTime.now();

    private final String message;
    private final T data;
    private final String path;
    private final String details;

    @Builder.Default
    private final boolean success = true;

    @Builder.Default
    private final List<ErrorDTO> errors = Collections.emptyList();

    public static <T> GenericResponseDTO<T> success(T data, String message) {
        return GenericResponseDTO.<T>builder()
                .httpStatus(HttpStatus.OK)
                .message(message)
                .data(data)
                .success(true)
                .build();
    }

    public static <T> GenericResponseDTO<T> error(HttpStatus status, String message, List<ErrorDTO> errors) {
        return GenericResponseDTO.<T>builder()
                .httpStatus(status)
                .message(message)
                .errors(errors)
                .success(false)
                .build();
    }

    public static <T> GenericResponseDTO<T> error(HttpStatus status, String message) {
        return GenericResponseDTO.<T>builder()
                .httpStatus(status)
                .message(message)
                .errors(Collections.emptyList())
                .success(false)
                .build();
    }
}