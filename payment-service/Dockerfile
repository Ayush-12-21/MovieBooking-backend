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
COPY payment-service/src payment-service/src

RUN mvn -q -N install
RUN mvn -q -pl common-library,payment-service -am package -DskipTests

### ---- Runtime stage ---------------------------------------------------- ###
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S spring && adduser -S spring -G spring
COPY --from=build /workspace/payment-service/target/payment-service.jar app.jar
USER spring:spring
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
