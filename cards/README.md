# Cards Service

Spring Boot REST service for retrieving and managing customer cards.

## Requirements

- Java 17

## Build and run

From this directory, build the executable JAR with the Maven wrapper:

```powershell
.\mvnw.cmd clean package
```

Run the application with the wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Or run the packaged JAR:

```powershell
java -jar target/cards-0.0.1-SNAPSHOT.jar
```

The service listens on port `9000` by default. Set `SERVER_PORT` to use a different port.

## API

Base URL: `http://localhost:9000`

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/cards?mobileNumber=12345` | Retrieve a customer's card. |
| `POST` | `/api/cards?mobileNumber=12345` | Create a card for the customer identified by the query parameter. |
| `PUT` | `/api/cards` | Update a card; send a `CardsDTO` JSON body. |
| `DELETE` | `/api/cards?mobileNumber=12345` | Delete a customer's card. |
| `GET` | `/api/build-version` | Return the configured build version. |
| `GET` | `/api/java-version` | Return the configured Java version value. |
| `GET` | `/api/service-info` | Return cards service information. |

Card lookup, creation, and deletion use a five-digit `mobileNumber` query parameter. `CardsDTO` updates include `mobileNumber`, `cardNumber`, `cardType`, `totalLimit`, `amountUsed`, and `availableAmount`.

Interactive API documentation is available at [http://localhost:9000/swagger-ui/index.html](http://localhost:9000/swagger-ui/index.html).

## Configuration

- The default profile uses an in-memory H2 database named `cardsDB`; data is lost when the service stops.
- The H2 console is available at `http://localhost:9000/h2-console` with JDBC URL `jdbc:h2:mem:cardsDB` and credentials `admin` / `admin`.
- The `qa` and `prod` Spring profiles provide environment-specific service metadata. Activate a profile when running the JAR, for example: `java -jar target/cards-0.0.1-SNAPSHOT.jar --spring.profiles.active=qa`.
- `SERVER_PORT` overrides the default port `9000`.

## Docker Compose

The shared workspace's `docker-compose.yaml` is in the sibling `acount` directory and starts account, loans, and cards together. It references the prebuilt images `fedeman/account:v1`, `fedeman/loans:v1`, and `fedeman/cards:v1`; it does not build images from local source changes.