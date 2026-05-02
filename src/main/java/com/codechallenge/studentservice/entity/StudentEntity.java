package com.codechallenge.studentservice.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.domain.Persistable;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Entity that represents a student in the database.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Table("students")
public class StudentEntity implements Persistable<String> {

  /**
   * Unique student identifier.
   */
  @Id
  private String id;

  /**
   * Student first name.
   */
  private String firstname;

  /**
   * Student last name.
   */
  private String lastname;

  /**
   * Student status.
   */
  private String status;

  /**
   * Student age.
   */
  private Integer age;

  /**
   * Indicates whether the entity should be treated as new.
   */
  @Transient
  private boolean newEntity = true;

  /**
   * Indicates whether this entity is new and should be inserted.
   *
   * @return {@code true} if the entity is new, otherwise {@code false}
   */
  @Override
  public boolean isNew() {
    return newEntity;
  }

  /**
   * Marks the entity as new.
   */
  public void markAsNew() {
    this.newEntity = true;
  }

}