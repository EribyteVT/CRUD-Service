# Use an official Maven image as the base image
FROM maven:3.9-eclipse-temurin-17 AS build
# Set the working directory in the container
WORKDIR /app
# Copy the pom.xml and the project files to the container
COPY pom.xml .
COPY src ./src
# Build the application using Maven
RUN mvn clean package -DskipTests
# Use an Eclipse Temurin JRE image as the runtime base image (the official openjdk image is deprecated)
FROM eclipse-temurin:17-jre
# Set the working directory in the container
WORKDIR /app
# Copy the built JAR file from the previous stage to the container
COPY --from=build /app/target/CRUD-1.0-SNAPSHOT.jar .
# Set the command to run the application
CMD ["java", "-jar", "CRUD-1.0-SNAPSHOT.jar"]
