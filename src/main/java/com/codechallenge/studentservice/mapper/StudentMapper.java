package com.codechallenge.studentservice.mapper;

import com.codechallenge.studentservice.api.model.CreateStudentRequest;
import com.codechallenge.studentservice.api.model.StudentResponse;
import com.codechallenge.studentservice.entity.StudentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

/**
 * Mapper for converting between student requests, entities, and responses.
 */
@Mapper(componentModel = "spring")
public interface StudentMapper {

  /**
   * Converts a create request into a student entity.
   *
   * @param request student creation data
   * @return student entity
   */
  @Mapping(target = "id", source = "request.id")
  @Mapping(target = "firstname", source = "request.name")
  @Mapping(target = "lastname", source = "request.lastname")
  @Mapping(target = "status", source = "request.status", qualifiedByName = "statusResponseToString")
  @Mapping(target = "age", source = "request.age")
  @Mapping(target = "newEntity", ignore = true)
  StudentEntity toEntity(CreateStudentRequest request);

  /**
   * Converts a create request into a new student entity.
   *
   * @param request student creation data
   * @return new student entity
   */
  default StudentEntity toNewEntity(CreateStudentRequest request) {
    StudentEntity entity = toEntity(request);
    entity.markAsNew();
    return entity;
  }

  /**
   * Converts a student entity into a response object.
   *
   * @param entity student entity
   * @return student response
   */
  @Mapping(target = "id", source = "entity.id")
  @Mapping(target = "name", source = "entity.firstname")
  @Mapping(target = "lastname", source = "entity.lastname")
  @Mapping(target = "status", source = "entity.status", qualifiedByName = "stringToStatusResponse")
  @Mapping(target = "age", source = "entity.age")
  StudentResponse toResponse(StudentEntity entity);

  /**
   * Converts the request status enum into a string value.
   *
   * @param status student status
   * @return status as string
   */
  @Named("statusResponseToString")
  default String statusResponseToString(CreateStudentRequest.StatusEnum status) {
    return status != null ? status.name() : null;
  }

  /**
   * Converts a string status into the response enum.
   *
   * @param status student status as string
   * @return student status enum
   */
  @Named("stringToStatusResponse")
  default StudentResponse.StatusEnum stringToStatusResponse(String status) {
    return status != null ? StudentResponse.StatusEnum.valueOf(status) : null;
  }

  /**
   * Returns a request copy with the provided generated id.
   *
   * @param request original request
   * @param id generated student id
   * @return request with assigned id
   */
  @Mapping(target = "id", source = "id")
  @Mapping(target = "name", source = "request.name")
  @Mapping(target = "lastname", source = "request.lastname")
  @Mapping(target = "status", source = "request.status")
  @Mapping(target = "age", source = "request.age")
  CreateStudentRequest withGeneratedId(CreateStudentRequest request, String id);

}