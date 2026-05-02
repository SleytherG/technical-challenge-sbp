package com.codechallenge.studentservice.repository;

import com.codechallenge.studentservice.entity.StudentEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.r2dbc.DataR2dbcTest;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


@DataR2dbcTest
class StudentRepositoryTest {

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
  @DisplayName("Should save student successfully")
  void shouldSaveStudentSuccessfully() {
    StudentEntity student = new StudentEntity();
    student.setId("STU010");
    student.setFirstname("Lucia");
    student.setLastname("Fernandez");
    student.setStatus("ACTIVE");
    student.setAge(24);
    student.markAsNew();

    StepVerifier.create(studentRepository.save(student))
        .assertNext(saved -> {
          assertNotNull(saved);
          assertEquals("STU010", saved.getId());
          assertEquals("Lucia", saved.getFirstname());
          assertEquals("Fernandez", saved.getLastname());
          assertEquals("ACTIVE", saved.getStatus());
          assertEquals(24, saved.getAge());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should find student by id")
  void shouldFindStudentById() {
    StepVerifier.create(studentRepository.findById("STU001"))
        .assertNext(student -> {
          assertEquals("STU001", student.getId());
          assertEquals("Juan", student.getFirstname());
          assertEquals("Perez", student.getLastname());
          assertEquals("ACTIVE", student.getStatus());
          assertEquals(20, student.getAge());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should find students by active status")
  void shouldFindStudentsByActiveStatus() {
    StepVerifier.create(studentRepository.findByStatus("ACTIVE"))
        .expectNextMatches(student ->
            "STU001".equals(student.getId()) && "ACTIVE".equals(student.getStatus()))
        .expectNextMatches(student ->
            "STU003".equals(student.getId()) && "ACTIVE".equals(student.getStatus()))
        .verifyComplete();
  }

  @Test
  @DisplayName("Should find students by inactive status")
  void shouldFindStudentsByInactiveStatus() {
    StepVerifier.create(studentRepository.findByStatus("INACTIVE"))
        .assertNext(student -> {
          assertEquals("STU002", student.getId());
          assertEquals("INACTIVE", student.getStatus());
        })
        .verifyComplete();
  }

  @Test
  @DisplayName("Should return empty when status does not exist")
  void shouldReturnEmptyWhenStatusDoesNotExist() {
    StepVerifier.create(studentRepository.findByStatus("SUSPENDED"))
        .verifyComplete();
  }

  @Test
  @DisplayName("Should find all students")
  void shouldFindAllStudents() {
    StepVerifier.create(studentRepository.findAll())
        .expectNextCount(3)
        .verifyComplete();
  }


}