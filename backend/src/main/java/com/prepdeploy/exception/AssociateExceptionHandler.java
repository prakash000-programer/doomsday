package com.prepdeploy.exception;

import com.prepdeploy.controller.AssociateProfileController;
import com.prepdeploy.controller.AssociateSkillController;
import com.prepdeploy.controller.SkillAnalysisController;
import com.prepdeploy.dto.associate.AssociateErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized REST exception handler scoped strictly to Member 2 controllers
 * so it never conflicts with global handlers owned by other modules.
 */
@RestControllerAdvice(assignableTypes = {
    AssociateProfileController.class,
    AssociateSkillController.class,
    SkillAnalysisController.class
})
public class AssociateExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<AssociateErrorResponse> handleValidation(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Validation failed for one or more fields.",
            request.getRequestURI(),
            fieldErrors
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<AssociateErrorResponse> handleConstraintViolation(
        ConstraintViolationException ex,
        HttpServletRequest request
    ) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ConstraintViolation<?> violation : ex.getConstraintViolations()) {
            String field = violation.getPropertyPath().toString();
            fieldErrors.putIfAbsent(field, violation.getMessage());
        }
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Validation failed for request parameters.",
            request.getRequestURI(),
            fieldErrors
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<AssociateErrorResponse> handleTypeMismatch(
        MethodArgumentTypeMismatchException ex,
        HttpServletRequest request
    ) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'.";
        return buildResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI(), null);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<AssociateErrorResponse> handleMissingParam(
        MissingServletRequestParameterException ex,
        HttpServletRequest request
    ) {
        String message = "Missing required request parameter '" + ex.getParameterName() + "'.";
        return buildResponse(HttpStatus.BAD_REQUEST, message, request.getRequestURI(), null);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AssociateErrorResponse> handleUnreadableBody(
        HttpMessageNotReadableException ex,
        HttpServletRequest request
    ) {
        return buildResponse(
            HttpStatus.BAD_REQUEST,
            "Malformed JSON request body or invalid field value.",
            request.getRequestURI(),
            null
        );
    }

    @ExceptionHandler({InvalidAssociateRequestException.class, IllegalArgumentException.class})
    public ResponseEntity<AssociateErrorResponse> handleInvalidRequest(
        RuntimeException ex,
        HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler({AssociateNotFoundException.class, AssociateSkillNotFoundException.class})
    public ResponseEntity<AssociateErrorResponse> handleNotFound(
        RuntimeException ex,
        HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler({DuplicateAssociateProfileException.class, DuplicateAssociateSkillException.class})
    public ResponseEntity<AssociateErrorResponse> handleConflict(
        RuntimeException ex,
        HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<AssociateErrorResponse> handleDataIntegrity(
        DataIntegrityViolationException ex,
        HttpServletRequest request
    ) {
        return buildResponse(
            HttpStatus.CONFLICT,
            "Database constraint violation: duplicate record or invalid reference.",
            request.getRequestURI(),
            null
        );
    }

    @ExceptionHandler(AccountIntegrationUnavailableException.class)
    public ResponseEntity<AssociateErrorResponse> handleIntegrationUnavailable(
        AccountIntegrationUnavailableException ex,
        HttpServletRequest request
    ) {
        return buildResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI(), null);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<AssociateErrorResponse> handleGeneric(
        Exception ex,
        HttpServletRequest request
    ) {
        return buildResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred while processing the request.",
            request.getRequestURI(),
            null
        );
    }

    private ResponseEntity<AssociateErrorResponse> buildResponse(
        HttpStatus status,
        String message,
        String path,
        Map<String, String> fieldErrors
    ) {
        AssociateErrorResponse body = new AssociateErrorResponse(
            status.value(),
            status.getReasonPhrase(),
            message,
            path,
            fieldErrors
        );
        return ResponseEntity.status(status).body(body);
    }
}
