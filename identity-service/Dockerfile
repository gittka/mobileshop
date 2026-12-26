FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Bound Maven heap so concurrent builds fit in constrained Docker Desktop memory.
ENV MAVEN_OPTS="-Xmx512m"

# Copy parent pom first
COPY pom.xml .
COPY common/pom.xml common/
COPY api-gateway/pom.xml api-gateway/
COPY user-service/pom.xml user-service/
COPY store-service/pom.xml store-service/
COPY catalog-service/pom.xml catalog-service/
COPY order-service/pom.xml order-service/
COPY payment-service/pom.xml payment-service/
COPY messaging-service/pom.xml messaging-service/
COPY review-service/pom.xml review-service/
COPY notification-service/pom.xml notification-service/
COPY admin-service/pom.xml admin-service/
COPY identity-service/pom.xml identity-service/

# Download dependencies
RUN mvn dependency:go-offline -B -pl identity-service -am

# Copy source code
COPY common/src common/src
COPY identity-service/src identity-service/src

# Build the application
RUN mvn clean package -DskipTests -pl identity-service -am

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Install dumb-init (signal handling) and curl (health checks)
RUN apk add --no-cache dumb-init curl

# Create non-root user
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup

# Copy built jar
COPY --from=builder /app/identity-service/target/*.jar app.jar

# Change ownership
RUN chown -R appuser:appgroup /app

USER appuser

EXPOSE 8081

ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseStringDeduplication"

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8081/actuator/health || exit 1

# Run with dumb-init
ENTRYPOINT ["dumb-init", "--", "sh", "-c", "java $JAVA_OPTS -jar app.jar"]