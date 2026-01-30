package org.shivam.exception.handler;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.shivam.dto.generic.GenericResponseDTO;
import org.shivam.exception.ResourceAlreadyExistsException;
import org.shivam.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Method to handle all other exceptions
     *
     * @param ex      - Exception
     * @param request - HttpServletRequest for current request
     * @return errorResponse - Response with GenericResponseDTO body
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GenericResponseDTO<?>> exceptionHandler(Exception ex, HttpServletRequest request) {

        log.error("Unexpected exception: ", ex);

        GenericResponseDTO<String> errorResponseDTO = GenericResponseDTO.<String>builder()
                .httpStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                .message("An unexpected error occurred")
                .path(request.getRequestURI())
                .details("Please check server logs for details and contact support with timestamp.")
                .success(false)
                .build();

        log.info("Exception resolved with return value: {}", errorResponseDTO);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<GenericResponseDTO<String>> resourceNotFoundExceptionHandler(ResourceNotFoundException ex,
                                                                                       HttpServletRequest request) {

        log.error("Unexpected exception: ", ex);

        GenericResponseDTO<String> errorResponseDTO = GenericResponseDTO.<String>builder()
                .httpStatus(HttpStatus.NOT_FOUND)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .details("Requested resource was not found. Please verify your request parameters.")
                .success(false)
                .errors(ex.getErrors())
                .build();

        log.info("Exception resolved with return value: {}", errorResponseDTO);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<GenericResponseDTO<String>> illegalArgumentExceptionHandler(IllegalArgumentException ex,
                                                                                      HttpServletRequest request) {

        log.error("Unexpected exception: ", ex);

        GenericResponseDTO<String> errorResponseDTO = GenericResponseDTO.<String>builder()
                .httpStatus(HttpStatus.BAD_REQUEST)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .details("Illegal arguments provided. Please verify your request parameters.")
                .success(false)
                .build();

        log.info("Exception resolved with return value: {}", errorResponseDTO);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
    }

    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<GenericResponseDTO<String>> resourceAlreadyExistsExceptionHandler(
            ResourceAlreadyExistsException ex,
            HttpServletRequest request) {

        log.error("Unexpected exception: ", ex);

        GenericResponseDTO<String> errorResponseDTO = GenericResponseDTO.<String>builder()
                .httpStatus(HttpStatus.CONFLICT)
                .message(ex.getMessage())
                .path(request.getRequestURI())
                .details("Requested resource already exists in the system. Please verify your request parameters.")
                .success(false)
                .errors(ex.getErrors())
                .build();

        log.info("Exception resolved with return value: {}", errorResponseDTO);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponseDTO);
    }
}
