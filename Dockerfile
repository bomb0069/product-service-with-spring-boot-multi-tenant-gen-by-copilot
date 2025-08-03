FROM openjdk:17-jdk-slim

# Install curl for downloading Maven wrapper if needed
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Set working directory
WORKDIR /app

# Copy Maven wrapper and pom.xml first (for better layer caching)
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# Make mvnw executable and ensure wrapper jar exists
RUN chmod +x ./mvnw && \
    if [ ! -f .mvn/wrapper/maven-wrapper.jar ]; then \
        curl -o .mvn/wrapper/maven-wrapper.jar \
        https://repo1.maven.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar; \
    fi

# Download dependencies (this layer will be cached if pom.xml doesn't change)
RUN ./mvnw dependency:go-offline -B

# Copy source code
COPY src ./src

# Build the application
RUN ./mvnw clean package -DskipTests

# Expose port
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "target/product-api-0.0.1-SNAPSHOT.jar"]
