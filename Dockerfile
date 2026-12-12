# Build the Spring Boot application with Java 17 and Maven.
FROM maven:3.9.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
RUN mvn -B clean package -DskipTests

# Run the application on a small Java 17 runtime image.
FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app
RUN apk upgrade --no-cache
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
COPY --from=build /app/target/*.jar ./app.jar
RUN chown appuser:appgroup app.jar
USER appuser
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]