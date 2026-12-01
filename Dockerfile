# Multi-stage Dockerfile for Quarkus application
# Stage 1: Build with Maven
FROM maven:3.9.9-eclipse-temurin-17-alpine AS builder

WORKDIR /app

# Copy Maven files first for dependency caching
COPY pom.xml .
COPY src/main/resources/application.yml src/main/resources/application.yml

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application (skip tests for faster build, tests run in CI)
RUN mvn package -DskipTests -B

# Stage 2: Runtime with JRE only
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Create non-root user for security
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup

# Copy the built JAR from builder stage
COPY --from=builder /app/target/quarkus-app/ ./quarkus-app/

# Change ownership to non-root user
RUN chown -R appuser:appgroup /app

USER appuser

# Expose the default Quarkus port
EXPOSE 8080

# Environment variables with defaults (can be overridden at runtime)
ENV QUARKUS_PROFILE=prod \
    JAVA_OPTS="-Xms256m -Xmx512m"

# Run the application
ENTRYPOINT ["java", "-jar", "quarkus-app/quarkus-run.jar"]