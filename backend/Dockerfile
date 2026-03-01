# =============================================================================
# Aegis Backend — Multi-stage Docker build
# Stage 1: Build the JAR with Maven
# Stage 2: Run the JAR on a minimal JRE image
# =============================================================================

# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS builder

WORKDIR /build
COPY pom.xml .
# Download dependencies separately to leverage Docker layer caching
RUN mvn dependency:go-offline -q

COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:17-jre-alpine

RUN addgroup -S aegis && adduser -S aegis -G aegis
USER aegis

WORKDIR /app
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
