# Stage 1: Build the application using Maven
FROM openjdk:21-jdk-slim as build

WORKDIR /app

COPY mvnw ./
COPY .mvn/ .mvn/

RUN chmod +x mvnw

COPY pom.xml ./
RUN ./mvnw dependency:go-offline


COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Create a minimal image to run the application
FROM openjdk:21-jdk-slim

WORKDIR /app

COPY --from=build /app/target/qwikbit-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]