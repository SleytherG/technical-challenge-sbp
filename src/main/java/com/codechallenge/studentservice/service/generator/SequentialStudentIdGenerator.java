package com.codechallenge.studentservice.service.generator;

import static com.codechallenge.studentservice.utils.Constants.FORMAT_ID_STUDENT;

import com.codechallenge.studentservice.repository.StudentRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

/**
 * Default implementation of {@link StudentIdGenerator} that generates
 * sequential student identifiers based on the current number of persisted students.
 *
 * <p>The generated identifier follows the configured student ID format pattern.
 */
@Component
public class SequentialStudentIdGenerator implements StudentIdGenerator {

  /**
   * Reactive repository used to determine the current number of students.
   */
  private final StudentRepository studentRepository;

  /**
   * Creates a new sequential student ID generator.
   *
   * @param studentRepository the student repository used to count existing students
   */
  public SequentialStudentIdGenerator(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
  }

  /**
   * Generates the next student identifier using the configured sequential format.
   *
   * <p>The identifier is built using the current number of students plus one.
   *
   * @return a reactive publisher containing the generated student identifier
   */
  @Override
  public Mono<String> generateId() {
    return studentRepository.count()
        .map(count -> String.format(FORMAT_ID_STUDENT, count + 1));
  }
}