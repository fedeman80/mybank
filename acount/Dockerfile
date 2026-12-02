FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B package

FROM amazoncorretto:21-al2023-headless
LABEL authors="fmz@home"
COPY --from=build /workspace/target/account-0.0.1-SNAPSHOT.jar account-0.0.1-SNAPSHOT.jar
ENTRYPOINT ["java", "-jar", "account-0.0.1-SNAPSHOT.jar"]