# Step 1: Use official JDK base image
FROM openjdk:17-jdk-slim

# Step 2: Set working directory
WORKDIR /app

# Step 3: Copy jar file to container
COPY target/TaskManagmentSystem-0.0.1-SNAPSHOT.jar app.jar

# Step 4: Expose port (same as Spring Boot default)
EXPOSE 8090

# Step 5: Run the jar
ENTRYPOINT ["java", "-jar", "app.jar"]
