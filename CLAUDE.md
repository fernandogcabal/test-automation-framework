# Test Automation Framework — Sistema Biblioteca

## What this project is
A Java API automation framework that tests the Sistema Biblioteca backend
(a Spring Boot REST API for managing users and books).
This repo only contains tests. It talks to the API over HTTP, never to the database.

## Stack
Java 21, Gradle 8.5, TestNG 7.9, RestAssured 6.0, Jackson, Allure, SLF4J.
DTOs are Java records.

## How to run
- Run all tests: ./gradlew test
- The backend API must be running locally first.
- Environment settings are read by ConfigManager.

## Project structure
- src/main/java/com/library/framework/api/ApiClient.java — reusable HTTP client
- src/main/java/com/library/framework/config/ — configuration
- src/main/java/com/library/framework/models/dto/ — request/response records
- src/test/java/com/library/framework/api/ — tests (users/, books/)
- AuthenticatedApiTest.java — base class that logs in and provides a JWT

## Rules
- Every test asserts the exact HTTP status code (e.g. 201, not "2xx").
- Every test cleans up the data it creates.
- Tests must not depend on each other or on run order.
- Reuse ApiClient; don't call RestAssured directly inside tests.
- Explain the plan before making large changes.