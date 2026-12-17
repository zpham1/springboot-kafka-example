# Spring Boot Kafka Example

A Java and Spring Boot application with REST APIs for wishlists and wishlist items, JPA persistence, and dependencies for Kafka messaging and SOAP web services.

## Requirements

- Java 25
- No separate Maven installation is required; the project includes the Maven Wrapper.

## Run the application

Start the application with:

```bash
./mvnw spring-boot:run
```

The embedded web server uses port `8080` by default. Wishlist endpoints are available under `/api/wishlists`.

## Wishlist API

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/wishlists` | Create a wishlist |
| `GET` | `/api/wishlists` | List wishlists |
| `GET` | `/api/wishlists/{wishlistId}` | Get a wishlist |
| `PUT` | `/api/wishlists/{wishlistId}` | Update a wishlist |
| `DELETE` | `/api/wishlists/{wishlistId}` | Delete a wishlist (returns `200` and a success message) |
| `POST` | `/api/wishlists/{wishlistId}/items` | Add an item |
| `GET` | `/api/wishlists/{wishlistId}/items` | List items |
| `GET` | `/api/wishlists/items/{itemId}` | Get an item |
| `PUT` | `/api/wishlists/items/{itemId}` | Update an item |
| `DELETE` | `/api/wishlists/items/{itemId}` | Delete an item (returns `200` and a success message) |

Every endpoint requires a `clientId` request header. For example, create a wishlist with:

```bash
curl -X POST http://localhost:8080/api/wishlists \
  -H 'clientId: web' \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId": "customer-123",
    "wishlistName": "Birthday ideas",
    "wishlistDescription": "Gift ideas"
  }'
```

The create response includes the generated `wishlistId` and a `Location` header. Use that ID in the item routes. Item request fields include `itemSourceId`, `itemLOB`, `itemSourceCode`, and `itemNotes`.

The `clientId` header sets the create channel for create APIs and the update channel for update and delete APIs. On create, create and update channels and timestamps are initialized to the same values. For example, delete a wishlist with:

```bash
curl -X DELETE 'http://localhost:8080/api/wishlists/{wishlistId}' \
  -H 'clientId: web'
```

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

Wishlist data is stored in an in-memory H2 database by default and is lost when the application stops. To enable the H2 web console for local development, start the app with the `local` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Then open `http://localhost:8080/h2-console` and connect with JDBC URL `jdbc:h2:mem:wishlistdb`, username `sa`, and a blank password. The console is disabled outside the local profile; configure a persistent production database before deployment if data must survive restarts.

Kafka audit events are published to and consumed from a configured Kafka broker. Configure a reachable broker with `spring.kafka.bootstrap-servers` before running the application; integration tests use an embedded broker.

## Dependencies

- Spring Boot Kafka starter
- Spring Data JPA starter
- H2 in-memory database
- Lombok
- Spring Boot Web MVC starter
- Spring Boot Web Services starter
- Corresponding test starters

## Tests

The test suite covers service and mapper unit behavior, repository queries, application startup, and wishlist API integration behavior:

```bash
./mvnw test
```
