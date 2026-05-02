package com.codechallenge.studentservice.controller;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.service.StudentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static com.codechallenge.studentservice.utils.Constants.STATUS_ACTIVE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class StudentControllerTest {

  @Mock
  private StudentService studentService;

  @Mock
  private ServerWebExchange exchange;

  @InjectMocks
  private StudentController studentController;

  private CreateStudentRequest createStudentRequest;

  private StudentResponse studentResponse;

  @BeforeEach
  void setUp() {
    createStudentRequest = new CreateStudentRequest()
        .id("STU001")
        .name("Juan")
        .lastname("Perez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(20);

    studentResponse = new StudentResponse()
        .id("STU001")
        .name("Juan")
        .lastname("Perez")
        .status(StudentResponse.StatusEnum.ACTIVE)
        .age(20);
  }

  @Test
  @DisplayName("Should create student successfully")
  void shouldCreateStudentSuccessfully() {

    Mockito.when(studentService.createStudent(createStudentRequest))
        .thenReturn(Mono.empty());

    Mono<ResponseEntity<Void>> result = studentController.createStudent(Mono.just(createStudentRequest), exchange);

    StepVerifier.create(result)
        .assertNext(response -> assertEquals(201, response.getStatusCode().value()))
        .verifyComplete();

    verify(studentService).createStudent(createStudentRequest);
  }

  @Test
  @DisplayName("Should get students by status successfully")
  void shouldGetStudentsByStatusSuccessfully() {

    Flux<StudentResponse> studentFlux = Flux.just(studentResponse);

    Mockito.when(studentService.getStudentsByStatus(STATUS_ACTIVE))
        .thenReturn(studentFlux);

    Mono<ResponseEntity<Flux<StudentResponse>>> result = studentController.getStudentsByStatus(STATUS_ACTIVE, exchange);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(200, response.getStatusCode().value());

          assertNotNull(response.getBody());
          StepVerifier.create(response.getBody())
              .assertNext(student -> {
                assertEquals("STU001", student.getId());
                assertEquals("Juan", student.getName());
                assertEquals("Perez", student.getLastname());
                assertEquals(StudentResponse.StatusEnum.ACTIVE, student.getStatus());
                assertEquals(20, student.getAge());
              })
              .verifyComplete();
        })
        .verifyComplete();

    verify(studentService).getStudentsByStatus(STATUS_ACTIVE);

  }

  @Test
  @DisplayName("Should get all students when status is null")
  void shouldGetAllStudentsWhenStatusIsNull() {
    Flux<StudentResponse> studentFlux = Flux.just(studentResponse);

    Mockito.when(studentService.getStudentsByStatus(null))
        .thenReturn(studentFlux);

    Mono<ResponseEntity<Flux<StudentResponse>>> result =
        studentController.getStudentsByStatus(null, exchange);

    StepVerifier.create(result)
        .assertNext(response -> {
          assertEquals(200, response.getStatusCode().value());

          assertNotNull(response.getBody());
          StepVerifier.create(response.getBody())
              .assertNext(student -> assertEquals("STU001", student.getId()))
              .verifyComplete();
        })
        .verifyComplete();

    verify(studentService).getStudentsByStatus(null);
  }

}