package com.codechallenge.studentservice.repository;

import com.codechallenge.studentservice.entity.StudentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

/**
 * Reactive repository for student data access operations.
 */
public interface StudentRepository extends ReactiveCrudRepository<StudentEntity, String> {

  /**
   * Finds students by status.
   *
   * @param status student status
   * @return reactive stream of students matching the given status
   */
  Flux<StudentEntity> findByStatus(String status);

}