package org.shivam.dto.generic;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL) // Ignore null fields in JSON response
public class GenericErrorResponse {

    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;

    private String details;
    private Map<String, String> validationErrors;
    private List<String> stackTrace; // For stack trace (use carefully, usually in dev only)

    public GenericErrorResponse(HttpStatus status, String message, String path) {
        this.timestamp = LocalDateTime.now();
        this.status = status.value();
        this.error = status.getReasonPhrase();
        this.message = message;
        this.path = path;
    }

    public GenericErrorResponse(HttpStatus status, String message, String path, String details) {
        this(status, message, path);
        this.details = details;
    }

    public GenericErrorResponse(HttpStatus status, String message, String path, Map<String, String> validationErrors) {
        this(status, message, path);
        this.validationErrors = validationErrors;
    }

    // Overloaded constructor for stack trace (USE WITH CAUTION, mainly for
    // development/debugging)
    public GenericErrorResponse(HttpStatus status, String message, String path, List<String> stackTrace) {
        this(status, message, path);
        this.stackTrace = stackTrace;
    }

    public static GenericErrorResponse of(HttpStatus status, String message, String path) {
        return new GenericErrorResponse(status, message, path);
    }

    public static GenericErrorResponse of(HttpStatus status, String message, String path, String details) {
        return new GenericErrorResponse(status, message, path, details);
    }

    public static GenericErrorResponse validationError(HttpStatus status, String message, String path,
                                                       Map<String, String> validationErrors) {
        return new GenericErrorResponse(status, message, path, validationErrors);
    }

    public static GenericErrorResponse withStackTrace(HttpStatus status, String message, String path,
                                                      List<String> stackTrace) {
        return new GenericErrorResponse(status, message, path, stackTrace);
    }
}