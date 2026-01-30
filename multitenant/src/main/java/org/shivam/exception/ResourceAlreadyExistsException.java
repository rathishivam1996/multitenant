package org.shivam.exception;

import lombok.Getter;
import org.shivam.dto.generic.ErrorDTO;

import java.util.List;

@Getter
public class ResourceAlreadyExistsException extends RuntimeException {

    private List<ErrorDTO> errors;

    public ResourceAlreadyExistsException(String message) {
        super(message);
    }

    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public ResourceAlreadyExistsException(List<ErrorDTO> errors) {
        super("Resource already exists");
        this.errors = errors;
    }

    public ResourceAlreadyExistsException(String message, List<ErrorDTO> errors) {
        super(message);
        this.errors = errors;
    }

    public ResourceAlreadyExistsException(String message, Throwable cause, List<ErrorDTO> errors) {
        super(message, cause);
        this.errors = errors;
    }
}
