package com.codechallenge.studentservice.service.validation;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.exception.BusinessValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;

import static com.codechallenge.studentservice.utils.Constants.AGE_MUST_BE_BETWEEN_RANGE;
import static com.codechallenge.studentservice.utils.Constants.REQUEST_MUST_NOT_BE_NULL;
import static org.junit.jupiter.api.Assertions.*;

class StudentBusinessValidatorTest {

  private StudentBusinessValidator studentBusinessValidator;

  @BeforeEach
  void setUp() {
    studentBusinessValidator = new StudentBusinessValidator();
  }

  @Test
  @DisplayName("Should emit BusinessValidationException when request is null")
  void shouldEmitBusinessValidationExceptionWhenRequestIsNull() {
    StepVerifier.create(studentBusinessValidator.validate(null))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(REQUEST_MUST_NOT_BE_NULL, error.getMessage());
        })
        .verify();
  }

  @Test
  @DisplayName("Should emit BusinessValidationException when age is null")
  void shouldEmitBusinessValidationExceptionWhenAgeIsNull() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU001")
        .name("Juan")
        .lastname("Perez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(AGE_MUST_BE_BETWEEN_RANGE, error.getMessage());
        })
        .verify();

  }

  @Test
  @DisplayName("Should emit BusinessValidationException when age is less than zero")
  void shouldEmitBusinessValidationExceptionWhenAgeIsLessThanZero() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU002")
        .name("Maria")
        .lastname("Lopez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(-1);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(AGE_MUST_BE_BETWEEN_RANGE, error.getMessage());
        })
        .verify();
  }

  @Test
  @DisplayName("Should emit BusinessValidationException when age is greater than one hundred twenty")
  void shouldEmitBusinessValidationExceptionWhenAgeIsGreaterThanOneHundredTwenty() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU003")
        .name("Carlos")
        .lastname("Gomez")
        .status(CreateStudentRequest.StatusEnum.INACTIVE)
        .age(121);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(AGE_MUST_BE_BETWEEN_RANGE, error.getMessage());
        })
        .verify();
  }

  @Test
  @DisplayName("Should validate request successfully when age is zero")
  void shouldValidateRequestSuccessfullyWhenAgeIsZero() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU004")
        .name("Lucia")
        .lastname("Fernandez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(0);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .assertNext(validatedRequest -> assertSame(request, validatedRequest))
        .verifyComplete();
  }

  @Test
  @DisplayName("Should validate request successfully when age is one hundred twenty")
  void shouldValidateRequestSuccessfullyWhenAgeIsOneHundredTwenty() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU005")
        .name("Diego")
        .lastname("Torres")
        .status(CreateStudentRequest.StatusEnum.INACTIVE)
        .age(120);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .assertNext(validatedRequest -> assertSame(request, validatedRequest))
        .verifyComplete();
  }

  @Test
  @DisplayName("Should validate request successfully when age is within valid range")
  void shouldValidateRequestSuccessfullyWhenAgeIsWithinValidRange() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU006")
        .name("Valeria")
        .lastname("Ramirez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(25);

    StepVerifier.create(studentBusinessValidator.validate(request))
        .assertNext(validatedRequest -> {
          assertSame(request, validatedRequest);
          assertEquals("STU006", validatedRequest.getId());
          assertEquals("Valeria", validatedRequest.getName());
          assertEquals("Ramirez", validatedRequest.getLastname());
          assertEquals(CreateStudentRequest.StatusEnum.ACTIVE, validatedRequest.getStatus());
          assertEquals(25, validatedRequest.getAge());
        })
        .verifyComplete();
  }

}