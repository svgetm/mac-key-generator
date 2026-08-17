# ================================
# Build stage
# ================================
FROM eclipse-temurin:17-jdk AS builder

WORKDIR /build

# Copy Maven wrapper
COPY mvnw .
COPY .mvn .mvn

# Copy project files
COPY pom.xml .
COPY src ./src

# Make wrapper executable
RUN chmod +x mvnw

# Build project
RUN ./mvnw clean package -DskipTests

# ================================
# Runtime stage
# ================================
FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy jar artifact
COPY --from=builder /build/target/*.jar app.jar

# Application port
EXPOSE 8080

# Run application
CMD ["java", "-jar", "app.jar"]