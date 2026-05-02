package com.codechallenge.studentservice.exception;

import com.codechallenge.studentservice.api.model.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.core.MethodParameter;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.support.WebExchangeBindException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.codechallenge.studentservice.utils.Constants.AGE_MUST_BE_BETWEEN_RANGE;
import static com.codechallenge.studentservice.utils.Constants.BUSINESS_VALIDATION_ERROR;
import static com.codechallenge.studentservice.utils.Constants.DEFAULT_VALIDATION_ERROR_MESSAGE;
import static com.codechallenge.studentservice.utils.Constants.STUDENT_ALREADY_EXISTS;
import static com.codechallenge.studentservice.utils.Constants.VALIDATION_ERROR;
import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

  private GlobalExceptionHandler globalExceptionHandler;

  @BeforeEach
  void setUp() {
    globalExceptionHandler = new GlobalExceptionHandler();
  }

  @Test
  @DisplayName("Should handle student already exists exception")
  void shouldHandleStudentAlreadyExistsException() {
    StudentAlreadyExistsException exception =
        new StudentAlreadyExistsException("STU001");

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleStudentAlreadyExists(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(409, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals(STUDENT_ALREADY_EXISTS, response.getBody().getCode());
          assertEquals(exception.getMessage(), response.getBody().getMessage());
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should handle business validation exception")
  void shouldHandleBusinessValidationException() {
    BusinessValidationException exception =
        new BusinessValidationException(AGE_MUST_BE_BETWEEN_RANGE);

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleBusinessValidation(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(400, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals(BUSINESS_VALIDATION_ERROR, response.getBody().getCode());
          assertEquals(exception.getMessage(), response.getBody().getMessage());
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should handle generic exception")
  void shouldHandleGenericException() {
    Exception exception = new Exception("Unexpected failure");

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleGenericException(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(500, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals("INTERNAL_SERVER_ERROR", response.getBody().getCode());
          assertEquals("Unexpected error occurred", response.getBody().getMessage());
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should handle web exchange bind exception with one field error")
  void shouldHandleWebExchangeBindExceptionWithOneFieldError() throws NoSuchMethodException {
    BeanPropertyBindingResult bindingResult =
        new BeanPropertyBindingResult(new Object(), "createStudentRequestMono");

    bindingResult.addError(new FieldError(
        "createStudentRequestMono",
        "age",
        121,
        false,
        new String[]{"Max.createStudentRequestMono.age"},
        new Object[]{
            new DefaultMessageSourceResolvable(new String[]{"createStudentRequestMono.age", "age"},
                null, "age"),
            120
        },
        "must be less than or equal to 120"
    ));

    MethodParameter methodParameter = new MethodParameter(
        TestHandlerMethods.class.getMethod("sampleMethod", String.class), 0);

    WebExchangeBindException exception =
        new WebExchangeBindException(methodParameter, bindingResult);

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleWebExchangeBindException(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(400, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals(VALIDATION_ERROR, response.getBody().getCode());
          assertEquals("age: must be less than or equal to 120", response.getBody().getMessage());
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should handle web exchange bind exception with multiple field errors")
  void shouldHandleWebExchangeBindExceptionWithMultipleFieldErrors() throws NoSuchMethodException {
    BeanPropertyBindingResult bindingResult =
        new BeanPropertyBindingResult(new Object(), "createStudentRequestMono");

    bindingResult.addError(new FieldError(
        "createStudentRequestMono",
        "name",
        "",
        false,
        new String[]{"NotBlank.createStudentRequestMono.name"},
        null,
        "must not be blank"
    ));

    bindingResult.addError(new FieldError(
        "createStudentRequestMono",
        "age",
        121,
        false,
        new String[]{"Max.createStudentRequestMono.age"},
        null,
        "must be less than or equal to 120"
    ));

    MethodParameter methodParameter = new MethodParameter(
        TestHandlerMethods.class.getMethod("sampleMethod", String.class), 0);

    WebExchangeBindException exception =
        new WebExchangeBindException(methodParameter, bindingResult);

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleWebExchangeBindException(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(400, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals(VALIDATION_ERROR, response.getBody().getCode());
          assertEquals(
              "name: must not be blank, age: must be less than or equal to 120",
              response.getBody().getMessage()
          );
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should handle web exchange bind exception with no field errors")
  void shouldHandleWebExchangeBindExceptionWithNoFieldErrors() throws NoSuchMethodException {
    BeanPropertyBindingResult bindingResult =
        new BeanPropertyBindingResult(new Object(), "createStudentRequestMono");

    MethodParameter methodParameter = new MethodParameter(
        TestHandlerMethods.class.getMethod("sampleMethod", String.class), 0);

    WebExchangeBindException exception =
        new WebExchangeBindException(methodParameter, bindingResult);

    Mono<ResponseEntity<ErrorResponse>> result =
        globalExceptionHandler.handleWebExchangeBindException(exception);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(400, response.getStatusCode().value());
          assertNotNull(response.getBody());
          assertEquals(VALIDATION_ERROR, response.getBody().getCode());
          assertEquals(DEFAULT_VALIDATION_ERROR_MESSAGE, response.getBody().getMessage());
          assertNotNull(response.getBody().getTimestamp());
        })
        .verifyComplete();
  }

  /**
   * Helper class used to obtain a {@link MethodParameter} instance for test purposes.
   */
  static class TestHandlerMethods {
    public void sampleMethod(String value) {
      // no-op
    }
  }

}