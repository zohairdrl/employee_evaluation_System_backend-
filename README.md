# employee_evaluation
Employee Evaluation System Backend

1. Introduction

The Employee Evaluation System is a backend application developed using Spring Boot.
It provides RESTful APIs to support employee evaluation-related operations and follows a clean layered architecture.

This application is designed to act as a backend service that can be connected to a frontend application or other systems.

2. Technology Stack

Programming Language: Java 17

Framework: Spring Boot 3.4.4

Build Tool: Maven

API Type: RESTful Web Services

ORM Framework: Spring Data JPA

Architecture: Controller – Service – Repository

Utility Library: Lombok

Database: Relational Database (SQL)

3. Project Details

Group ID: com.drl.hr

Artifact ID: EmployeeEvaluationSystem

Version: 1.0.0

Application Type: Backend REST API

4. Application Architecture

The application follows a layered architecture:

4.1 Controller Layer

Handles HTTP requests

Exposes REST APIs

Sends responses in JSON format

4.2 Service Layer

Contains business logic

Processes data before sending it to repository or controller

4.3 Repository Layer

Communicates with the database

Uses Spring Data JPA for CRUD operations

5. Project Folder Structure
EmployeeEvaluationSystem
│
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com.drl.hr
│   │   │       ├── controller
│   │   │       ├── service
│   │   │       ├── repository
│   │   │       └── model
│   │   └── resources
│   │       └── application.properties
│
├── target
├── pom.xml
├── mvnw / mvnw.cmd

6. Lombok Usage

The project uses Lombok to reduce boilerplate code such as:

Getters and Setters

Constructors

toString(), equals(), and hashCode()

Lombok helps in keeping the code clean and readable.

7. Database

SQL scripts are included in the project

Table and sequence creation is handled using SQL files

Database configuration is managed through application.properties

8. Running the Application
Prerequisites

Java 17 installed

Maven installed (or Maven Wrapper)

Steps to Run

Open command prompt or terminal

Navigate to the project directory

Run the following command:

mvn spring-boot:run


The application will start on port 8080.

9. REST API Overview

The application exposes REST APIs

Supported HTTP methods:

GET

POST

PUT

DELETE

Data is exchanged using JSON format

10. Conclusion

The Employee Evaluation System backend is a scalable and well-structured Spring Boot application.
It follows best practices such as layered architecture, RESTful design, and clean code principles.