package com.codechallenge.studentservice.service.validation;

import static com.codechallenge.studentservice.utils.Constants.AGE_MUST_BE_BETWEEN_RANGE;
import static com.codechallenge.studentservice.utils.Constants.REQUEST_MUST_NOT_BE_NULL;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.exception.BusinessValidationException;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Component responsible for validating business rules related to student creation.
 *
 * <p>This validator performs application-level validations that are independent
 * from transport or persistence concerns.
 */
@Component
public class StudentBusinessValidator {

  /**
   * Validates the business rules for a student creation request.
   *
   * <p>The request must not be null and the student age must be within
   * the supported range.
   *
   * @param request the student creation request to validate
   * @return a reactive publisher containing the validated request if valid,
   *     or an error if any business rule is violated
   */
  public Mono<CreateStudentRequest> validate(CreateStudentRequest request) {
    if (request == null) {
      return Mono.error(new BusinessValidationException(REQUEST_MUST_NOT_BE_NULL));
    }
    if (request.getAge() == null || request.getAge() < 0 || request.getAge() > 120) {
      return Mono.error(new BusinessValidationException(AGE_MUST_BE_BETWEEN_RANGE));
    }
    return Mono.just(request);
  }
}