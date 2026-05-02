package com.codechallenge.studentservice.exception;

import static com.codechallenge.studentservice.utils.Constants.BUSINESS_VALIDATION_ERROR;
import static com.codechallenge.studentservice.utils.Constants.DEFAULT_VALIDATION_ERROR_MESSAGE;
import static com.codechallenge.studentservice.utils.Constants.FIELD_ERROR_SEPARATOR;
import static com.codechallenge.studentservice.utils.Constants.INTERNAL_SERVER_ERROR;
import static com.codechallenge.studentservice.utils.Constants.STUDENT_ALREADY_EXISTS;
import static com.codechallenge.studentservice.utils.Constants.UNEXPECTED_ERROR_OCCURRED;
import static com.codechallenge.studentservice.utils.Constants.VALIDATION_ERROR;
import static com.codechallenge.studentservice.utils.Constants.VALIDATION_ERRORS_SEPARATOR;

import com.codechallenge.studentservice.api.model.ErrorResponse;
import java.time.OffsetDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;

/**
 * Global exception handler that centralizes error handling for the application.
 *
 * <p>This class transforms application, business, and validation exceptions into
 * standardized HTTP responses based on the {@link ErrorResponse} contract model.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

  /**
   * Handles the exception thrown when a student with the same identifier already exists.
   *
   * @param ex the thrown exception
   * @return a reactive HTTP 409 response with standardized error details
   */
  @ExceptionHandler(StudentAlreadyExistsException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleStudentAlreadyExists(
      StudentAlreadyExistsException ex) {
    return Mono.just(ResponseEntity.status(HttpStatus.CONFLICT).body(buildErrorResponse(
        STUDENT_ALREADY_EXISTS,
        ex.getMessage()
    )));
  }

  /**
   * Handles business validation exceptions produced by the application logic.
   *
   * @param ex the thrown exception
   * @return a reactive HTTP 400 response with standardized error details
   */
  @ExceptionHandler(BusinessValidationException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleBusinessValidation(
      BusinessValidationException ex) {
    return Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildErrorResponse(
        BUSINESS_VALIDATION_ERROR,
        ex.getMessage()
    )));
  }

  /**
   * Handles request validation errors triggered during request binding and contract validation.
   *
   * @param ex the thrown binding exception
   * @return a reactive HTTP 400 response with standardized validation error details
   */
  @ExceptionHandler(WebExchangeBindException.class)
  public Mono<ResponseEntity<ErrorResponse>> handleWebExchangeBindException(
      WebExchangeBindException ex) {
    return Mono.just(ResponseEntity.badRequest()
        .body(buildErrorResponse(VALIDATION_ERROR, buildWebExchangeBindFieldErrors(ex))));
  }

  /**
   * Handles unexpected unclassified exceptions.
   *
   * @param ex the thrown exception
   * @return a reactive HTTP 500 response with standardized error details
   */
  @ExceptionHandler(Exception.class)
  public Mono<ResponseEntity<ErrorResponse>> handleGenericException(Exception ex) {
    return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(buildErrorResponse(INTERNAL_SERVER_ERROR, UNEXPECTED_ERROR_OCCURRED)));
  }

  /**
   * Builds a standardized error response object.
   *
   * @param code the error code associated with the failure
   * @param message the descriptive error message
   * @return the populated error response
   */
  private ErrorResponse buildErrorResponse(String code, String message) {
    return new ErrorResponse()
        .code(code)
        .message(message)
        .timestamp(OffsetDateTime.now());
  }

  /**
   * Builds a readable validation error message from request field binding errors.
   *
   * @param ex the binding exception containing field validation errors
   * @return a concatenated validation error message
   */
  private String buildWebExchangeBindFieldErrors(WebExchangeBindException ex) {
    return ex.getFieldErrors()
        .stream()
        .map(error -> error.getField() + FIELD_ERROR_SEPARATOR + error.getDefaultMessage())
        .reduce((a, b) -> a + VALIDATION_ERRORS_SEPARATOR + b)
        .orElse(DEFAULT_VALIDATION_ERROR_MESSAGE);
  }
}