# ----------------------------------------------------------------------------
# Stage 1: Build the Application
# ----------------------------------------------------------------------------
FROM eclipse-temurin:21-jdk-alpine AS builder

# Set working directory inside the container
WORKDIR /app

# Copy Maven project files for efficient caching
COPY pom.xml .
COPY mvnw .
COPY .mvn .mvn

# Make Maven wrapper executable
RUN chmod +x mvnw

# Copy source code
COPY src ./src

# Build the Spring Boot application, skipping tests
RUN ./mvnw clean package -DskipTests

# ----------------------------------------------------------------------------
# Stage 2: Create the Final Runtime Image
# ----------------------------------------------------------------------------
FROM eclipse-temurin:21-jre-alpine

# Set working directory
WORKDIR /app

# Copy the built JAR from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose application port
EXPOSE 8080

# Command to run the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
