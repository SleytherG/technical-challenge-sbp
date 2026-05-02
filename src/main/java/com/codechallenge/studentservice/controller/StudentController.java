package com.codechallenge.studentservice.controller;

import com.codechallenge.studentservice.api.StudentsApi;
import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * REST controller for student management.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class StudentController implements StudentsApi {

  private final StudentService studentService;

  /**
   * Creates a new student.
   *
   * @param createStudentRequest student data to create
   * @param exchange request context
   * @return HTTP 201 response if creation is successful
   */
  @Override
  public Mono<ResponseEntity<Void>> createStudent(
      Mono<CreateStudentRequest> createStudentRequest, ServerWebExchange exchange) {
    return createStudentRequest
        .flatMap(studentService::createStudent)
        .thenReturn(ResponseEntity.status(201).build());
  }

  /**
   * Retrieves students by status or all students if the parameter is not provided.
   *
   * @param status student status
   * @param exchange request context
   * @return HTTP 200 response with the student list
   */
  @Override
  public Mono<ResponseEntity<Flux<StudentResponse>>> getStudentsByStatus(
      String status, ServerWebExchange exchange) {
    return Mono.just(ResponseEntity.ok(studentService.getStudentsByStatus(status)));
  }
}