# Spring Boot Kafka Example

A Java and Spring Boot application scaffold with dependencies for Kafka messaging, REST-style web applications, and SOAP web services.

> **Current status:** The application currently only starts the Spring Boot application context. It does not yet define HTTP endpoints, Kafka producers or consumers, SOAP services, or Kafka broker configuration.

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

Kafka-related dependencies are included, but this project does not currently set `spring.kafka.bootstrap-servers` or define messaging components. Configure a reachable Kafka broker and add producer or consumer code when implementing Kafka messaging.

## Project layout

```text
src/
  main/
    java/com/example/springbootkafkaexample/
      SpringbootKafkaExampleApplication.java
    resources/
      application.properties
  test/
    java/com/example/springbootkafkaexample/
      SpringbootKafkaExampleApplicationTests.java
pom.xml
```

## Dependencies

- Spring Boot Kafka starter
- Spring Boot Web MVC starter
- Spring Boot Web Services starter
- Corresponding test starters

## Tests

The current test suite verifies that the Spring application context loads:

```bash
./mvnw test
```
