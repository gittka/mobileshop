FROM maven:3.9.6-eclipse-temurin-21 AS builder

WORKDIR /app

# Copy parent pom first
COPY pom.xml .
COPY common/pom.xml common/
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

# Install curl for health checks
RUN apk add --no-cache curl

# Create non-root user
RUN addgroup -g 1000 -S appgroup && \
    adduser -u 1000 -S appuser -G appgroup

# Copy built jar
COPY --from=builder /app/identity-service/target/*.jar app.jar

# Change ownership
RUN chown appuser:appgroup app.jar

USER appuser

EXPOSE 8081

ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:+UseStringDeduplication"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]