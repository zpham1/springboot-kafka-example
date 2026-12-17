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

All API routes except `/api/wishlists/health` require a signed OAuth2 access token in the `Authorization: Bearer <token>` header. Read routes require the `wishlist.read` scope; create, update, and delete routes require `wishlist.write`. The API validates token signature, issuer, expiration, and the `wishlist-api` audience. Create/update audit channels come from the validated JWT's `client_id` claim (or `azp` for providers such as Keycloak), not from caller-controlled request data.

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

For local development, start the included Keycloak test identity provider:

```bash
docker compose -f docker-compose.local.yml up -d
```

The local realm imports a client with read/write scopes and the `wishlist-api` audience. These development-only credentials must not be used in production. Start the app in one terminal:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

In another terminal, obtain a token and send a request:

```bash
TOKEN=$(curl -s -X POST http://localhost:8081/realms/wishlist/protocol/openid-connect/token \
  -H 'Content-Type: application/x-www-form-urlencoded' \
  -d 'grant_type=client_credentials' \
  -d 'client_id=wishlist-local-client' \
  -d 'client_secret=local-only-client-secret' | jq -r .access_token)
curl -X POST http://localhost:8080/api/wishlists \
  -H "Authorization: Bearer $TOKEN" \
  -H 'Content-Type: application/json' \
  -d '{
    "customerId": "customer-123",
    "wishlistName": "Birthday ideas",
    "wishlistDescription": "Gift ideas"
  }'
```

The create response includes the generated `wishlistId` and a `Location` header. Use that ID in the item routes. Item request fields include `itemSourceId`, `itemLOB`, `itemSourceCode`, and `itemNotes`.

For a protected read, request a token with `wishlist.read`; for a write, use a token with `wishlist.write`. On create, create and update channels and timestamps are initialized to the same values. The authenticated client ID is recorded as the update channel on updates and deletes. Stop the local identity provider with:

```bash
docker compose -f docker-compose.local.yml down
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

Production must set `OAUTH2_ISSUER_URI`, `OAUTH2_JWK_SET_URI`, and `OAUTH2_AUDIENCE` to values for the deployed API and trusted identity provider. The application does not provide production credentials or an identity provider.

Wishlist data is stored in an in-memory H2 database by default and is lost when the application stops. To enable the H2 web console for local development, start the app with the `local` profile:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

Then open `http://localhost:8080/h2-console` and connect with JDBC URL `jdbc:h2:mem:wishlistdb`, username `sa`, and a blank password. The console is disabled outside the local profile; configure a persistent production database before deployment if data must survive restarts.

Kafka audit events are published to and consumed from a configured Kafka broker. Configure a reachable broker with `spring.kafka.bootstrap-servers` before running the application; integration tests use an embedded broker. Security integration tests use Spring Security's mock JWT support and do not require Keycloak.

## Dependencies

- Spring Boot Kafka starter
- Spring Data JPA starter
- H2 in-memory database
- Lombok
- Spring Boot Web MVC starter
- Spring Security OAuth2 Resource Server
- Spring Boot Web Services starter
- Corresponding test starters

## Tests

The test suite covers service and mapper unit behavior, repository queries, application startup, and wishlist API integration behavior:

```bash
./mvnw test
```
