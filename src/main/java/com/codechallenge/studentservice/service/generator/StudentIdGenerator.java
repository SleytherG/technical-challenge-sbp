package com.codechallenge.studentservice.service.generator;

import reactor.core.publisher.Mono;

/**
 * Strategy interface for generating student identifiers.
 *
 * <p>Implementations may provide different ID generation mechanisms
 * depending on business or technical requirements.
 */
public interface StudentIdGenerator {

  /**
   * Generates a new student identifier.
   *
   * @return a reactive publisher containing the generated student identifier
   */
  Mono<String> generateId();
}