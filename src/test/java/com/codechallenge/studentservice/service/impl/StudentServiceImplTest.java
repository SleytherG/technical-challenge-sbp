package com.codechallenge.studentservice.service.impl;

import static com.codechallenge.studentservice.utils.Constants.AGE_MUST_BE_BETWEEN_RANGE;
import static com.codechallenge.studentservice.utils.Constants.REQUEST_MUST_NOT_BE_NULL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.entity.StudentEntity;
import com.codechallenge.studentservice.exception.BusinessValidationException;
import com.codechallenge.studentservice.exception.StudentAlreadyExistsException;
import com.codechallenge.studentservice.mapper.StudentMapper;
import com.codechallenge.studentservice.repository.StudentRepository;
import com.codechallenge.studentservice.service.generator.StudentIdGenerator;
import com.codechallenge.studentservice.service.validation.StudentBusinessValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

  @Mock
  private StudentRepository studentRepository;

  @Mock
  private StudentMapper studentMapper;

  @Mock
  private StudentBusinessValidator studentBusinessValidator;

  @Mock
  private StudentIdGenerator studentIdGenerator;

  @InjectMocks
  private StudentServiceImpl studentService;

  private CreateStudentRequest requestWithId;
  private CreateStudentRequest requestWithoutId;
  private CreateStudentRequest generatedRequest;
  private StudentEntity studentEntity;
  private StudentResponse studentResponse;

  @BeforeEach
  void setUp() {
    requestWithId = new CreateStudentRequest()
        .id("STU010")
        .name("Juan")
        .lastname("Perez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(20);

    requestWithoutId = new CreateStudentRequest()
        .name("Maria")
        .lastname("Lopez")
        .status(CreateStudentRequest.StatusEnum.INACTIVE)
        .age(22);

    generatedRequest = new CreateStudentRequest()
        .id("STU009")
        .name("Maria")
        .lastname("Lopez")
        .status(CreateStudentRequest.StatusEnum.INACTIVE)
        .age(22);

    studentEntity = new StudentEntity();
    studentEntity.setId("STU010");
    studentEntity.setFirstname("Juan");
    studentEntity.setLastname("Perez");
    studentEntity.setStatus("ACTIVE");
    studentEntity.setAge(20);

    studentResponse = new StudentResponse()
        .id("STU010")
        .name("Juan")
        .lastname("Perez")
        .status(StudentResponse.StatusEnum.ACTIVE)
        .age(20);
  }

  @Test
  @DisplayName("Should create student when id is provided and does not exist")
  void shouldCreateStudentWhenIdIsProvidedAndDoesNotExist() {

    Mockito.when(studentBusinessValidator.validate(requestWithId))
            .thenReturn(Mono.just(requestWithId));

    Mockito.when(studentRepository.findById("STU010"))
        .thenReturn(Mono.empty());

    Mockito.when(studentMapper.toNewEntity(requestWithId))
        .thenReturn(studentEntity);

    Mockito.when(studentRepository.save(studentEntity))
        .thenReturn(Mono.just(studentEntity));

    StepVerifier.create(studentService.createStudent(requestWithId))
        .verifyComplete();

    verify(studentBusinessValidator).validate(requestWithId);
    verify(studentRepository).findById("STU010");
    verify(studentMapper).toNewEntity(requestWithId);
    verify(studentRepository).save(studentEntity);
  }

  @Test
  @DisplayName("Should create student when id is generated")
  void shouldCreateStudentWhenIdIsGenerated() {
    StudentEntity generatedEntity = new StudentEntity();
    generatedEntity.setId("STU009");
    generatedEntity.setFirstname("Maria");
    generatedEntity.setLastname("Lopez");
    generatedEntity.setStatus("INACTIVE");
    generatedEntity.setAge(22);

    Mockito.when(studentBusinessValidator.validate(requestWithoutId))
            .thenReturn(Mono.just(requestWithoutId));

    Mockito.when(studentIdGenerator.generateId())
            .thenReturn(Mono.just("STU009"));

    Mockito.when(studentRepository.findById("STU009"))
        .thenReturn(Mono.empty());

    Mockito.when(studentMapper.withGeneratedId(requestWithoutId, "STU009"))
        .thenReturn(generatedRequest);

    Mockito.when(studentMapper.toNewEntity(generatedRequest))
        .thenReturn(generatedEntity);

    Mockito.when(studentRepository.save(generatedEntity))
        .thenReturn(Mono.just(generatedEntity));

    StepVerifier.create(studentService.createStudent(requestWithoutId))
        .verifyComplete();

    verify(studentBusinessValidator).validate(requestWithoutId);
    verify(studentIdGenerator).generateId();
    verify(studentRepository).findById("STU009");
    verify(studentMapper).withGeneratedId(requestWithoutId, "STU009");
    verify(studentMapper).toNewEntity(generatedRequest);
    verify(studentRepository).save(generatedEntity);
  }

  @Test
  @DisplayName("Should throw exception when provided id already exists")
  void shouldThrowExceptionWhenProvidedIdAlreadyExists() {

    Mockito.when(studentBusinessValidator.validate(requestWithId))
            .thenReturn(Mono.just(requestWithId));

    Mockito.when(studentRepository.findById("STU010"))
        .thenReturn(Mono.just(studentEntity));

    StepVerifier.create(studentService.createStudent(requestWithId))
        .expectError(StudentAlreadyExistsException.class)
        .verify();

    verify(studentBusinessValidator).validate(requestWithId);
    verify(studentRepository).findById("STU010");
    verify(studentRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should throw exception when generated id already exists")
  void shouldThrowExceptionWhenGeneratedIdAlreadyExists() {

    Mockito.when(studentBusinessValidator.validate(requestWithoutId))
            .thenReturn(Mono.just(requestWithoutId));

    Mockito.when(studentIdGenerator.generateId())
            .thenReturn(Mono.just("STU009"));

    Mockito.when(studentRepository.findById("STU009"))
        .thenReturn(Mono.just(studentEntity));

    Mockito.when(studentMapper.withGeneratedId(requestWithoutId, "STU009"))
        .thenReturn(generatedRequest);

    StepVerifier.create(studentService.createStudent(requestWithoutId))
        .expectError(StudentAlreadyExistsException.class)
        .verify();

    verify(studentBusinessValidator).validate(requestWithoutId);
    verify(studentIdGenerator).generateId();
    verify(studentRepository).findById("STU009");
    verify(studentRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should emit error when request is null")
  void shouldThrowExceptionWhenRequestIsNull() {

    Mockito.when(studentBusinessValidator.validate(Mockito.isNull()))
            .thenReturn(Mono.error(new BusinessValidationException(REQUEST_MUST_NOT_BE_NULL)));

    StepVerifier.create(studentService.createStudent(null))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(REQUEST_MUST_NOT_BE_NULL, error.getMessage());
        })
        .verify();

    verify(studentBusinessValidator).validate(null);
    verify(studentRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should throw exception when age is less than zero")
  void shouldThrowExceptionWhenAgeIsLessThanZero() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU011")
        .name("Carlos")
        .lastname("Gomez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(-1);

    Mockito.when(studentBusinessValidator.validate(request))
            .thenReturn(Mono.error(new BusinessValidationException(AGE_MUST_BE_BETWEEN_RANGE)));

    StepVerifier.create(studentService.createStudent(request))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(AGE_MUST_BE_BETWEEN_RANGE, error.getMessage());
        })
        .verify();

    verify(studentBusinessValidator).validate(request);
    verify(studentRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should throw exception when age is greater than one hundred twenty")
  void shouldThrowExceptionWhenAgeIsGreaterThanOneHundredTwenty() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU012")
        .name("Lucia")
        .lastname("Fernandez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(121);

    Mockito.when(studentBusinessValidator.validate(request))
            .thenReturn(Mono.error(new BusinessValidationException(AGE_MUST_BE_BETWEEN_RANGE)));

    StepVerifier.create(studentService.createStudent(request))
        .expectErrorSatisfies(error -> {
          assertEquals(BusinessValidationException.class, error.getClass());
          assertEquals(AGE_MUST_BE_BETWEEN_RANGE, error.getMessage());
        })
        .verify();

    verify(studentBusinessValidator).validate(request);
    verify(studentRepository, never()).save(any());
  }

  @Test
  @DisplayName("Should get students by status")
  void shouldGetStudentsByStatus() {
    Mockito.when(studentRepository.findByStatus("ACTIVE"))
        .thenReturn(Flux.just(studentEntity));

    Mockito.when(studentMapper.toResponse(studentEntity))
        .thenReturn(studentResponse);

    StepVerifier.create(studentService.getStudentsByStatus(" active "))
        .expectNext(studentResponse)
        .verifyComplete();

    verify(studentRepository).findByStatus("ACTIVE");
    verify(studentRepository, never()).findAll();
    verify(studentMapper).toResponse(studentEntity);
  }

  @Test
  @DisplayName("Should get all students when status is null")
  void shouldGetAllStudentsWhenStatusIsNull() {
    Mockito.when(studentRepository.findAll())
        .thenReturn(Flux.just(studentEntity));

    Mockito.when(studentMapper.toResponse(studentEntity))
        .thenReturn(studentResponse);

    StepVerifier.create(studentService.getStudentsByStatus(null))
        .expectNext(studentResponse)
        .verifyComplete();

    verify(studentRepository).findAll();
    verify(studentRepository, never()).findByStatus(any());
    verify(studentMapper).toResponse(studentEntity);
  }

  @Test
  @DisplayName("Should get all students when status is blank")
  void shouldGetAllStudentsWhenStatusIsBlank() {
    Mockito.when(studentRepository.findAll())
        .thenReturn(Flux.just(studentEntity));

    Mockito.when(studentMapper.toResponse(studentEntity))
        .thenReturn(studentResponse);

    StepVerifier.create(studentService.getStudentsByStatus("   "))
        .expectNext(studentResponse)
        .verifyComplete();

    verify(studentRepository).findAll();
    verify(studentRepository, never()).findByStatus(any());
    verify(studentMapper).toResponse(studentEntity);
  }
}