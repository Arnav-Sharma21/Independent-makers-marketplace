package edu.sst.independentmakersmarketplace.exception;

import edu.sst.independentmakersmarketplace.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Centralized REST exception handler returning consistent {@link ErrorResponse} payloads.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(SellerProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleSellerProfileNotFound(
            SellerProfileNotFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleProductNotFound(
            ProductNotFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateSellerProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateSellerProfileEmail(
            DuplicateSellerProfileEmailException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            String message = fieldError.getDefaultMessage() != null
                    ? fieldError.getDefaultMessage()
                    : "Invalid value";
            errors.putIfAbsent(fieldError.getField(), message);
        }
        for (ObjectError objectError : ex.getBindingResult().getGlobalErrors()) {
            String message = objectError.getDefaultMessage() != null
                    ? objectError.getDefaultMessage()
                    : "Invalid request";
            errors.putIfAbsent(objectError.getObjectName(), message);
        }
        return build(HttpStatus.BAD_REQUEST, "Validation failed", request, errors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            Exception ex,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (ex instanceof ConstraintViolationException violationEx) {
            for (ConstraintViolation<?> violation : violationEx.getConstraintViolations()) {
                String path = violation.getPropertyPath().toString();
                int lastDot = path.lastIndexOf('.');
                String paramName = lastDot >= 0 ? path.substring(lastDot + 1) : path;
                errors.putIfAbsent(paramName, violation.getMessage());
            }
        } else if (ex instanceof HandlerMethodValidationException methodEx) {
            for (ParameterValidationResult result : methodEx.getParameterValidationResults()) {
                String paramName = result.getMethodParameter().getParameterName();
                String key = paramName != null ? paramName : "parameter";
                result.getResolvableErrors().stream()
                        .findFirst()
                        .ifPresent(err -> errors.putIfAbsent(
                                key,
                                err.getDefaultMessage() != null ? err.getDefaultMessage() : "Invalid value"
                        ));
            }
        }
        return build(HttpStatus.BAD_REQUEST, "Invalid request parameter", request, errors);
    }

    @ExceptionHandler({
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            MissingPathVariableException.class
    })
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception ex,
            HttpServletRequest request
    ) {
        if (ex instanceof MethodArgumentTypeMismatchException mismatchEx) {
            String name = mismatchEx.getName();
            String message = "Invalid value for parameter '" + name + "'";
            return build(HttpStatus.BAD_REQUEST, message, request, Map.of(name, "Invalid parameter type"));
        }
        if (ex instanceof MissingServletRequestParameterException missingEx) {
            String name = missingEx.getParameterName();
            String message = "Missing required query parameter '" + name + "'";
            return build(HttpStatus.BAD_REQUEST, message, request, Map.of(name, "Required query parameter is missing"));
        }
        if (ex instanceof MissingPathVariableException missingPathEx) {
            String name = missingPathEx.getVariableName();
            String message = "Missing required path variable '" + name + "'";
            return build(HttpStatus.BAD_REQUEST, message, request, Map.of(name, "Required path variable is missing"));
        }
        return build(HttpStatus.BAD_REQUEST, "Malformed or unreadable JSON request body", request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotAcceptable(
            HttpMediaTypeNotAcceptableException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_ACCEPTABLE, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return build(HttpStatus.NOT_FOUND, "Resource not found", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Unhandled exception for {} {}", request.getMethod(), request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> build(
            HttpStatus status,
            String message,
            HttpServletRequest request,
            Map<String, String> errors
    ) {
        ErrorResponse body = new ErrorResponse(
                status.value(),
                message,
                request.getRequestURI(),
                errors
        );
        return ResponseEntity.status(status).body(body);
    }
}
