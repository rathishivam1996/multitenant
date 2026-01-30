package org.shivam.exception;

import lombok.Getter;
import org.shivam.dto.generic.ErrorDTO;

import java.util.List;

@Getter
public class ResourceNotFoundException extends RuntimeException {

    private List<ErrorDTO> errors;

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Exception e) {
        super(message, e);
    }

    public ResourceNotFoundException(List<ErrorDTO> errors) {
        super("Resource not found");
        this.errors = errors;
    }


    public ResourceNotFoundException(String message, List<ErrorDTO> errors) {
        super(message);
        this.errors = errors;
    }

    public ResourceNotFoundException(String message, Exception e, List<ErrorDTO> errors) {
        super(message, e);
        this.errors = errors;
    }

}
