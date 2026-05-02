package com.codechallenge.studentservice.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Utility class that contains application constants.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class Constants {

  public static final String STATUS_ACTIVE = "ACTIVE";
  public static final String STATUS_INACTIVE = "INACTIVE";
  public static final String EMPTY = "";
  public static final String STUDENT_ALREADY_EXISTS = "STUDENT_ALREADY_EXISTS";
  public static final String STUDENT_WITH_ID = "Student with id ";
  public static final String ALREADY_EXISTS = " already exists";
  public static final String REQUEST_MUST_NOT_BE_NULL = "Request must not be null";
  public static final String AGE_MUST_BE_BETWEEN_RANGE = "Age must be between 0 and 120";
  public static final String BUSINESS_VALIDATION_ERROR = "BUSINESS_VALIDATION_ERROR";
  public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
  public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
  public static final String FORMAT_ID_STUDENT = "STU%03d";
  public static final String FIELD_ERROR_SEPARATOR = ": ";
  public static final String VALIDATION_ERRORS_SEPARATOR = ", ";
  public static final String DEFAULT_VALIDATION_ERROR_MESSAGE = "Validation Error";
  public static final String UNEXPECTED_ERROR_OCCURRED = "Unexpected error occurred";


}
