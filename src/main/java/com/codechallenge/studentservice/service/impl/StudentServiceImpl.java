package com.codechallenge.studentservice.service.impl;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.exception.StudentAlreadyExistsException;
import com.codechallenge.studentservice.mapper.StudentMapper;
import com.codechallenge.studentservice.repository.StudentRepository;
import com.codechallenge.studentservice.service.StudentService;
import com.codechallenge.studentservice.service.generator.StudentIdGenerator;
import com.codechallenge.studentservice.service.validation.StudentBusinessValidator;
import java.util.Locale;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Default implementation of {@link StudentService}.
 *
 * <p>This service orchestrates student creation and retrieval operations by coordinating
 * validation, identifier generation, duplicate verification, persistence, and mapping.
 */
@Service
public class StudentServiceImpl implements StudentService {

  /**
   * Reactive repository used for student persistence operations.
   */
  private final StudentRepository studentRepository;

  /**
   * Mapper used to convert between API models and persistence entities.
   */
  private final StudentMapper studentMapper;

  /**
   * Component responsible for business validation rules.
   */
  private final StudentBusinessValidator studentBusinessValidator;

  /**
   * Strategy used to generate student identifiers when one is not provided.
   */
  private final StudentIdGenerator studentIdGenerator;

  /**
   * Creates a new student service implementation.
   *
   * @param studentRepository the student repository
   * @param studentMapper the student mapper
   * @param studentBusinessValidator the business validator
   * @param studentIdGenerator the student identifier generator
   */
  public StudentServiceImpl(
      StudentRepository studentRepository,
      StudentMapper studentMapper,
      StudentBusinessValidator studentBusinessValidator,
      StudentIdGenerator studentIdGenerator
  ) {
    this.studentRepository = studentRepository;
    this.studentMapper = studentMapper;
    this.studentBusinessValidator = studentBusinessValidator;
    this.studentIdGenerator = studentIdGenerator;
  }

  /**
   * Creates a new student after validating business rules, resolving the identifier,
   * checking for duplicates, and persisting the entity.
   *
   * @param request the student creation request
   * @return a reactive completion signal when the student has been created
   */
  @Override
  public Mono<Void> createStudent(CreateStudentRequest request) {
    return studentBusinessValidator.validate(request)
        .flatMap(this::assignOrValidateId)
        .flatMap(this::saveStudent)
        .then();
  }

  /**
   * Retrieves students filtered by status, or all students if no status is provided.
   *
   * @param status the optional student status filter
   * @return a reactive stream of student responses
   */
  @Override
  public Flux<StudentResponse> getStudentsByStatus(String status) {
    return Mono.justOrEmpty(status)
        .map(this::normalizeStatus)
        .filter(value -> !value.isBlank())
        .flatMapMany(studentRepository::findByStatus)
        .switchIfEmpty(Flux.defer(studentRepository::findAll))
        .map(studentMapper::toResponse);
  }

  /**
   * Persists a student after converting the request into a new entity.
   *
   * @param request the student creation request
   * @return a reactive completion signal when the student has been saved
   */
  private Mono<Void> saveStudent(CreateStudentRequest request) {
    return Mono.just(request)
        .map(studentMapper::toNewEntity)
        .flatMap(studentRepository::save)
        .then();
  }

  /**
   * Normalizes a status value by trimming whitespace and converting it to uppercase.
   *
   * @param status the input status value
   * @return the normalized status value
   */
  private String normalizeStatus(String status) {
    return status.trim().toUpperCase(Locale.ROOT);
  }

  /**
   * Assigns a generated identifier when the request does not provide one, or validates
   * that the provided identifier does not already exist.
   *
   * @param request the student creation request
   * @return a reactive publisher containing the request with a valid identifier
   */
  private Mono<CreateStudentRequest> assignOrValidateId(CreateStudentRequest request) {
    if (request.getId() != null && !request.getId().isBlank()) {
      return validateIdDoesNotExist(request.getId()).thenReturn(request);
    }

    return studentIdGenerator.generateId()
        .flatMap(generatedId -> validateIdDoesNotExist(generatedId)
            .thenReturn(studentMapper.withGeneratedId(request, generatedId))
        );
  }

  /**
   * Verifies that a student identifier does not already exist in the database.
   *
   * @param id the student identifier to validate
   * @return a reactive completion signal if the identifier does not exist,
   *     or an error if it is already present
   */
  private Mono<Void> validateIdDoesNotExist(String id) {
    return studentRepository.findById(id)
        .flatMap(existing -> Mono.error(new StudentAlreadyExistsException(id)))
        .then();
  }
}