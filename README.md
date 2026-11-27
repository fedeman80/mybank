# MyBank Microservices

MyBank is a small banking application split into three Spring Boot REST services:

| Service | Module directory | Default port | Purpose |
| --- | --- | ---: | --- |
| Accounts | [`acount`](acount/README.md) | `8080` | Create, retrieve, update, and delete customers and their accounts. |
| Loans | [`loans`](loans/README.md) | `8090` | Manage customer loan records. |
| Cards | [`cards`](cards/README.md) | `9000` | Manage customer card records. |

Each module README contains service-specific API routes, request details, configuration, and run instructions.

## Requirements

- Java 17 to build and run services locally.
- Docker with the Compose plugin to run the preconfigured multi-service stack.

## Run with Docker Compose

From the repository root, start the services with:

```powershell
docker compose -f acount\docker-compose.yaml up -d
```

Stop the stack with:

```powershell
docker compose -f acount\docker-compose.yaml down
```

The Compose file starts the account, loans, and cards services using the prebuilt images `fedeman/account:v1`, `fedeman/loans:v1`, and `fedeman/cards:v1`. It does not build the local source code, so local changes are not included in these images.

## Build and run locally

Each service is an independent Maven project with its own wrapper. From the repository root, build and run a service by entering its module directory and invoking the wrapper. For example, for the account service:

```powershell
Set-Location acount
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Use `loans` or `cards` instead of `acount` to work with those services. Each service also supports running its packaged JAR; see its module README for the exact artifact name and commands. The default local ports are `8080` (accounts), `8090` (loans), and `9000` (cards). Set `SERVER_PORT` to override a service's port.

## API documentation

When running a service locally, its interactive Swagger UI is available at:

- Accounts: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Loans: [http://localhost:8090/swagger-ui/index.html](http://localhost:8090/swagger-ui/index.html)
- Cards: [http://localhost:9000/swagger-ui/index.html](http://localhost:9000/swagger-ui/index.html)

## Data and profiles

Each service uses its own in-memory H2 database by default. Data is temporary and is lost when that service stops. The modules also provide `qa` and `prod` Spring profiles for environment-specific settings; consult the corresponding module README and configuration files before using them.
