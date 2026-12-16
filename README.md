# Spring Boot Kafka Example

A Java and Spring Boot application scaffold with dependencies for Kafka messaging, JPA persistence, REST-style web applications, and SOAP web services.

> **Current status:** The application includes a JPA `WishlistEntity` entity and `WishlistRepository` backed by an in-memory H2 database. It does not yet define HTTP endpoints, Kafka producers or consumers, SOAP services, or Kafka broker configuration.

## Requirements

- Java 25
- No separate Maven installation is required; the project includes the Maven Wrapper.

## Run the application

Start the application with:

```bash
./mvnw spring-boot:run
```

The embedded web server uses port `8080` by default. Since no controllers or web services are implemented yet, the application does not currently expose an application endpoint.

To build a package:

```bash
./mvnw package
```

To run the tests:

```bash
./mvnw test
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

## Configuration

The default configuration is in `src/main/resources/application.properties`:

```properties
spring.application.name=springboot-kafka-example
```

Spring Boot configuration can be overridden with command-line arguments, environment variables, or additional configuration files. For example, set `SERVER_PORT` to change the embedded server port.

The `WishlistEntity` entity and `WishlistRepository` demonstrate persistence using an in-memory H2 database. The repository extends `JpaRepository<WishlistEntity, String>`, providing standard CRUD operations. Lombok generates the entity's getters, setters, builder, and constructors. Data is temporary and is lost when the application stops. To use a persistent database, add its JDBC driver and configure the datasource in `application.properties`.

Kafka-related dependencies are included, but this project does not currently set `spring.kafka.bootstrap-servers` or define messaging components. Configure a reachable Kafka broker and add producer or consumer code when implementing Kafka messaging.

## Project layout

```text
src/
  main/
    java/com/example/springbootkafkaexample/
      SpringbootKafkaExampleApplication.java
      repository/
        WishlistRepository.java
      wishlist/
        Wishlist.java
    resources/
      application.properties
  test/
    java/com/example/springbootkafkaexample/
      SpringbootKafkaExampleApplicationTests.java
pom.xml
```

## Dependencies

- Spring Boot Kafka starter
- Spring Data JPA starter
- H2 in-memory database
- Lombok
- Spring Boot Web MVC starter
- Spring Boot Web Services starter
- Corresponding test starters

## Tests

The current test suite verifies that the Spring application context loads:

```bash
./mvnw test
```
