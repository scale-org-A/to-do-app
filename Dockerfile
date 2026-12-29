# Step 1: Build Stage
FROM maven:3.9.8-eclipse-temurin-17-alpine AS build

# Set the working directory in the container
WORKDIR /app

# Copy the pom.xml and download the dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy the source code and build the application
COPY src ./src
RUN mvn clean package -DskipTests

# Step 2: Run the application
# Use a lightweight base image with OpenJDK to run the application
FROM eclipse-temurin:17.0.1_12-jre-alpine

# Set the working directory in the container
WORKDIR /app

# Copy the built JAR file from the build stage
COPY --from=build /app/target/todoapp.jar .

# Expose the port the application runs on
EXPOSE 8080

# Run the application
CMD ["java", "-jar", "todoapp.jar"]

# docker build -t alpjakop/todoapp:v1.0.0 .
# docker run -p 8080:8080 alpjakop/todoapp:v1.0.0
# docker push alpjakop/todoapp:v1.0.0