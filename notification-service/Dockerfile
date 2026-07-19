# syntax=docker/dockerfile:1

### ---- Build stage ---------------------------------------------------- ###
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
COPY common-library/pom.xml common-library/pom.xml
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY auth-service/pom.xml auth-service/pom.xml
COPY movie-service/pom.xml movie-service/pom.xml
COPY booking-service/pom.xml booking-service/pom.xml
COPY payment-service/pom.xml payment-service/pom.xml
COPY notification-service/pom.xml notification-service/pom.xml

COPY common-library/src common-library/src
COPY notification-service/src notification-service/src

RUN mvn -q -N install
RUN mvn -q -pl common-library,notification-service -am package -DskipTests

### ---- Runtime stage ---------------------------------------------------- ###
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/notification-service/target/notification-service.jar app.jar
USER spring:spring
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
