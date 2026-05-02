package com.codechallenge.studentservice.integration;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.entity.StudentEntity;
import com.codechallenge.studentservice.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureWebTestClient
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class StudentIntegrationTest {

  @Autowired
  private WebTestClient webTestClient;

  @Autowired
  private StudentRepository studentRepository;

  @BeforeEach
  void setUp() {
    StudentEntity student1 = new StudentEntity();
    student1.setId("STU001");
    student1.setFirstname("Juan");
    student1.setLastname("Perez");
    student1.setStatus("ACTIVE");
    student1.setAge(20);
    student1.markAsNew();

    StudentEntity student2 = new StudentEntity();
    student2.setId("STU002");
    student2.setFirstname("Maria");
    student2.setLastname("Lopez");
    student2.setStatus("INACTIVE");
    student2.setAge(22);
    student2.markAsNew();

    StudentEntity student3 = new StudentEntity();
    student3.setId("STU003");
    student3.setFirstname("Carlos");
    student3.setLastname("Gomez");
    student3.setStatus("ACTIVE");
    student3.setAge(19);
    student3.markAsNew();

    studentRepository.deleteAll()
        .thenMany(studentRepository.saveAll(Flux.just(student1, student2, student3)))
        .blockLast();
  }

  @Test
  @DisplayName("Should create student with generated ID")
  void shouldCreateStudentWithGeneratedId() {
    CreateStudentRequest request = new CreateStudentRequest()
        .name("Lucia")
        .lastname("Fernandez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(24);

    webTestClient.post()
        .uri("/api/v1/students")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .exchange()
        .expectStatus()
        .isCreated();

    List<StudentEntity> students = studentRepository.findAll().collectList().block();

    assertThat(students).isNotNull();
    assertThat(students).hasSize(4);
    assertThat(students)
        .extracting(StudentEntity::getId)
        .contains("STU004");
    assertThat(students)
        .extracting(StudentEntity::getFirstname)
        .contains("Lucia");
  }

  @Test
  @DisplayName("Should create student with provided ID")
  void shouldCreateStudentWithProvidedId() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU010")
        .name("Andres")
        .lastname("Castillo")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(21);

    webTestClient.post()
        .uri("/api/v1/students")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .exchange()
        .expectStatus()
        .isCreated();

    StudentEntity savedStudent = studentRepository.findById("STU010").block();

    assertThat(savedStudent).isNotNull();
    assertThat(savedStudent.getFirstname()).isEqualTo("Andres");
    assertThat(savedStudent.getLastname()).isEqualTo("Castillo");
    assertThat(savedStudent.getStatus()).isEqualTo("ACTIVE");
    assertThat(savedStudent.getAge()).isEqualTo(21);

  }

  @Test
  @DisplayName("Should return conflict when student id already exists")
  void shouldReturnConflictWhenStudentIdAlreadyExists() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU001")
        .name("Pedro")
        .lastname("Sanchez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(30);

    webTestClient.post()
        .uri("/api/v1/students")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .exchange()
        .expectStatus().isEqualTo(409)
        .expectBody()
        .jsonPath("$.code").isEqualTo("STUDENT_ALREADY_EXISTS")
        .jsonPath("$.message").isEqualTo("Student with id STU001 already exists")
        .jsonPath("$.timestamp").exists();
  }

  @Test
  @DisplayName("Should return bad request when age is invalid")
  void shouldReturnBadRequestWhenAgeIsInvalid() {
    CreateStudentRequest request = new CreateStudentRequest()
        .name("Valeria")
        .lastname("Ramirez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(121);

    webTestClient.post()
        .uri("/api/v1/students")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(request)
        .exchange()
        .expectStatus().isBadRequest()
        .expectBody()
        .jsonPath("$.code").isEqualTo("VALIDATION_ERROR")
        .jsonPath("$.message").isEqualTo("age: must be less than or equal to 120")
        .jsonPath("$.message").value(message ->
            assertThat(message.toString()).contains("age"))
        .jsonPath("$.message").value(message ->
            assertThat(message.toString()).contains("120"))
        .jsonPath("$.timestamp").exists();
  }

  @Test
  @DisplayName("Should get all students when status is not provided")
  void shouldGetAllStudentsWhenStatusIsNotProvided() {

    webTestClient.get()
        .uri("/api/v1/students")
        .exchange()
        .expectStatus().isOk()
        .expectBody()
        .jsonPath("$.length()").isEqualTo(3)
        .jsonPath("$[0].id").exists()
        .jsonPath("$[0].id").isEqualTo("STU001")
        .jsonPath("$[0].name").exists()
        .jsonPath("$[0].name").isEqualTo("Juan")
        .jsonPath("$[0].lastname").exists()
        .jsonPath("$[0].lastname").isEqualTo("Perez")
        .jsonPath("$[0].status").exists()
        .jsonPath("$[0].status").isEqualTo("ACTIVE")
        .jsonPath("$[0].age").exists()
        .jsonPath("$[0].age").isEqualTo(20);

  }

  @Test
  @DisplayName("Should get students by status ACTIVE")
  void shouldGetStudentsByStatusActive() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/students")
            .queryParam("status", "ACTIVE")
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody()
        .jsonPath("$.length()").isEqualTo(2)
        .jsonPath("$[0].status").isEqualTo("ACTIVE")
        .jsonPath("$[1].status").isEqualTo("ACTIVE");
  }

  @Test
  @DisplayName("Should get students by status inactive")
  void shouldGetStudentsByStatusInactive() {
    webTestClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/api/v1/students")
            .queryParam("status", "INACTIVE")
            .build())
        .exchange()
        .expectStatus().isOk()
        .expectBody()
        .jsonPath("$.length()").isEqualTo(1)
        .jsonPath("$[0].status").isEqualTo("INACTIVE")
        .jsonPath("$[0].id").isEqualTo("STU002");
  }


}
