
# -------------------------------
# Stage 1: Build the application
# -------------------------------
FROM maven:3.9-eclipse-temurin-25 AS build

WORKDIR /app

# Copy Maven configuration
COPY pom.xml .

# Copy source code
COPY src ./src

# Build Spring Boot executable JAR
RUN mvn -B clean package -DskipTests


# -------------------------------
# Stage 2: Run the application
# -------------------------------
FROM eclipse-temurin:25-jre

WORKDIR /app

# Copy only the executable JAR
COPY --from=build /app/target/*.jar app.jar

# Render will provide the PORT environment variable
EXPOSE 8080

# Start Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
