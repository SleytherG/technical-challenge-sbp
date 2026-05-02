# Student Service - Reactive Contract-First API

## Descripción general

`student-service` es un microservicio reactivo desarrollado con **Java 17**, **Spring Boot**, **Spring WebFlux** y **Spring Data R2DBC**, orientado a la gestión de alumnos.

La solución fue construida con enfoque **contract-first**, usando **OpenAPI** como fuente de verdad para definir:

- endpoints
- contratos de request/response
- validaciones de entrada
- códigos de estado esperados
- estructura uniforme de errores

El servicio permite:

- registrar alumnos
- consultar alumnos por estado
- validar reglas funcionales y de negocio
- manejar duplicidad de identificadores
- responder con errores estandarizados
- persistir información en una base de datos H2 en memoria
- validar el comportamiento con pruebas unitarias, de persistencia e integración

---

## Objetivo técnico

El objetivo de esta implementación no fue solo cumplir el requerimiento funcional, sino construir una solución que también permita demostrar:

- diseño limpio
- separación de responsabilidades
- consistencia reactiva de extremo a extremo
- uso correcto de Spring WebFlux
- pruebas automatizadas
- principios SOLID
- patrones de diseño aplicados con criterio
- facilidad de explicación durante una entrevista técnica

---

## Stack tecnológico

- **Java 17**
- **Spring Boot 3**
- **Spring WebFlux**
- **Spring Data R2DBC**
- **H2 Database**
- **OpenAPI / Swagger**
- **MapStruct**
- **JUnit 5**
- **Mockito**
- **Reactor Test**
- **Gradle**

---

## Enfoque de arquitectura

La aplicación sigue una **arquitectura por capas limpia**, manteniendo separadas las responsabilidades principales del sistema.

### Estructura

```text
src/main/java/com/codechallenge/studentservice
├── controller
├── entity
├── exception
├── mapper
├── repository
├── service
│   ├── generator
│   ├── impl
│   └── validation
└── utils