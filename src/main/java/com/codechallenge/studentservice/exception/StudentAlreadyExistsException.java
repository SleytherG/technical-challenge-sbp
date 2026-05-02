package com.codechallenge.studentservice.exception;

import static com.codechallenge.studentservice.utils.Constants.ALREADY_EXISTS;
import static com.codechallenge.studentservice.utils.Constants.STUDENT_WITH_ID;

/**
 * Exception thrown when trying to register a student that already exists.
 */
public class StudentAlreadyExistsException extends RuntimeException {

  /**
   * Creates a new exception with the duplicated student identifier.
   *
   * @param studentId student identifier
   */
  public StudentAlreadyExistsException(String studentId) {
    super(STUDENT_WITH_ID + studentId + ALREADY_EXISTS);
  }
}