# Account Service (`acount`)

Spring Boot REST service for managing bank customers and their accounts.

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
java -jar target/acount-0.0.1-SNAPSHOT.jar
```

The service listens on port `8080` by default. Set `SERVER_PORT` to use a different port.

## API

Base URL: `http://localhost:8080`

| Method | Path | Description |
| --- | --- | --- |
| `POST` | `/api/accounts` | Create a customer and associated account(s); send a `CustomerDTO` JSON body. |
| `GET` | `/api/accounts?mobileNumber=12345` | Retrieve a customer and associated account(s). |
| `PUT` | `/api/accounts` | Update a customer and associated account(s); send a `CustomerDTO` JSON body. |
| `DELETE` | `/api/accounts?mobileNumber=12345` | Delete a customer and associated account(s). |
| `GET` | `/api/build-version` | Return the configured build version. |
| `GET` | `/api/java-version` | Return the configured Java version value. |
| `GET` | `/api/service-info` | Return account service information. |

The `CustomerDTO` body contains `name`, `mobileNumber`, `email`, and `accounts`. Mobile numbers must contain five digits. Account entries use the `AccountsDTO` fields `accountNumber`, `accountType`, and `branchAddress`.

Interactive API documentation is available at [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html).

## Configuration

- The default profile uses an in-memory H2 database named `accountDB`; data is lost when the service stops.
- The H2 console is available at `http://localhost:8080/h2-console` with JDBC URL `jdbc:h2:mem:accountDB` and credentials `admin` / `admin`.
- The `qa` and `prod` Spring profiles provide environment-specific service metadata. Activate a profile when running the JAR, for example: `java -jar target/acount-0.0.1-SNAPSHOT.jar --spring.profiles.active=qa`.
- `SERVER_PORT` overrides the default port `8080`.

## Docker Compose

The shared workspace's `docker-compose.yaml` is in the `acount` directory and starts account, loans, and cards together. It references the prebuilt images `fedeman/account:v1`, `fedeman/loans:v1`, and `fedeman/cards:v1`; it does not build images from local source changes.