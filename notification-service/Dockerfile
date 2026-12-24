# Build stage
FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Bound Maven heap so concurrent builds fit in constrained Docker Desktop memory.
ENV MAVEN_OPTS="-Xmx512m"

# Copy parent pom first for dependency resolution
COPY pom.xml .
COPY common/pom.xml common/
COPY api-gateway/pom.xml api-gateway/
COPY identity-service/pom.xml identity-service/
COPY user-service/pom.xml user-service/
COPY store-service/pom.xml store-service/
COPY catalog-service/pom.xml catalog-service/
COPY order-service/pom.xml order-service/
COPY payment-service/pom.xml payment-service/
COPY messaging-service/pom.xml messaging-service/
COPY review-service/pom.xml review-service/
COPY admin-service/pom.xml admin-service/
COPY notification-service/pom.xml notification-service/

# Download dependencies (cached layer)
RUN mvn dependency:go-offline -pl notification-service -am -B

# Copy source code
COPY common/src common/src
COPY notification-service/src notification-service/src

# Build the application
RUN mvn clean package -pl notification-service -am -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Create non-root user
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup

# Install dumb-init (signal handling) and curl (health checks)
RUN apk add --no-cache dumb-init curl

# Copy jar from builder
COPY --from=builder /app/notification-service/target/*.jar app.jar

# Change ownership
RUN chown -R appuser:appgroup /app

USER appuser

# Expose port
EXPOSE 8089

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8089/actuator/health || exit 1

# Run with dumb-init
ENTRYPOINT ["dumb-init", "--"]
CMD ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]
