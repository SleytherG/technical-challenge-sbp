package com.codechallenge.studentservice.service;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service interface for student operations.
 */
public interface StudentService {

  /**
   * Creates a new student.
   *
   * @param request student data to create
   * @return reactive operation without response body
   */
  Mono<Void> createStudent(CreateStudentRequest request);

  /**
   * Retrieves students by status, or all students if status is not provided.
   *
   * @param status student status filter
   * @return reactive stream of students
   */
  Flux<StudentResponse> getStudentsByStatus(String status);

}