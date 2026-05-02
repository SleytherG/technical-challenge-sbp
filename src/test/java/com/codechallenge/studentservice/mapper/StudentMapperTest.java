package com.codechallenge.studentservice.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.entity.StudentEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

class StudentMapperTest {

  private StudentMapper studentMapper;

  @BeforeEach
  void setUp() {
    studentMapper = Mappers.getMapper(StudentMapper.class);
  }

  @Test
  @DisplayName("Should map create student request to entity")
  void shouldMapCreateStudentRequestToEntity() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU001")
        .name("Juan")
        .lastname("Perez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(20);

    StudentEntity entity = studentMapper.toEntity(request);

    assertEquals("STU001", entity.getId());
    assertEquals("Juan", entity.getFirstname());
    assertEquals("Perez", entity.getLastname());
    assertEquals("ACTIVE", entity.getStatus());
    assertEquals(20, entity.getAge());
    assertTrue(entity.isNew());
  }

  @Test
  @DisplayName("Should map create student request to new entity")
  void shouldMapCreateStudentRequestToNewEntity() {
    CreateStudentRequest request = new CreateStudentRequest()
        .id("STU002")
        .name("Maria")
        .lastname("Lopez")
        .status(CreateStudentRequest.StatusEnum.INACTIVE)
        .age(22);

    StudentEntity entity = studentMapper.toNewEntity(request);

    assertEquals("STU002", entity.getId());
    assertEquals("Maria", entity.getFirstname());
    assertEquals("Lopez", entity.getLastname());
    assertEquals("INACTIVE", entity.getStatus());
    assertEquals(22, entity.getAge());
    assertTrue(entity.isNew());
  }

  @Test
  @DisplayName("Should map entity to response")
  void shouldMapEntityToResponse() {
    StudentEntity entity = new StudentEntity();
    entity.setId("STU003");
    entity.setFirstname("Carlos");
    entity.setLastname("Gomez");
    entity.setStatus("ACTIVE");
    entity.setAge(19);

    StudentResponse response = studentMapper.toResponse(entity);

    assertEquals("STU003", response.getId());
    assertEquals("Carlos", response.getName());
    assertEquals("Gomez", response.getLastname());
    assertEquals(StudentResponse.StatusEnum.ACTIVE, response.getStatus());
    assertEquals(19, response.getAge());
  }

  @Test
  @DisplayName("Should convert status enum to string")
  void shouldConvertStatusEnumToString() {
    String status = studentMapper.statusResponseToString(CreateStudentRequest.StatusEnum.ACTIVE);

    assertEquals("ACTIVE", status);
  }

  @Test
  @DisplayName("Should return empty string when status enum is null")
  void shouldReturnEmptyStringWhenStatusEnumIsNull() {
    String status = studentMapper.statusResponseToString(null);

    assertEquals(null, status);
  }

  @Test
  @DisplayName("Should convert string to status enum")
  void shouldConvertStringToStatusEnum() {
    StudentResponse.StatusEnum status = studentMapper.stringToStatusResponse("INACTIVE");

    assertEquals(StudentResponse.StatusEnum.INACTIVE, status);
  }

  @Test
  @DisplayName("Should return null when string status is null")
  void shouldReturnNullWhenStringStatusIsNull() {
    StudentResponse.StatusEnum status = studentMapper.stringToStatusResponse(null);

    assertNull(status);
  }

  @Test
  @DisplayName("Should return request with generated id")
  void shouldReturnRequestWithGeneratedId() {
    CreateStudentRequest request = new CreateStudentRequest()
        .name("Lucia")
        .lastname("Fernandez")
        .status(CreateStudentRequest.StatusEnum.ACTIVE)
        .age(24);

    CreateStudentRequest result = studentMapper.withGeneratedId(request, "STU010");

    assertEquals("STU010", result.getId());
    assertEquals("Lucia", result.getName());
    assertEquals("Fernandez", result.getLastname());
    assertEquals(CreateStudentRequest.StatusEnum.ACTIVE, result.getStatus());
    assertEquals(24, result.getAge());
  }
}