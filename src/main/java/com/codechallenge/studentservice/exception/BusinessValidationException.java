package com.codechallenge.studentservice.exception;

/**
 * Exception thrown when a business rule validation fails.
 */
public class BusinessValidationException extends RuntimeException {

  /**
   * Creates a new business validation exception with the provided message.
   *
   * @param message detailed validation error message
   */
  public BusinessValidationException(String message) {
    super(message);
  }
}