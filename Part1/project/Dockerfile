FROM amazoncorretto:23

#Working directory inside the container
WORKDIR /app

#app jar copy
COPY target/project-management-system-0.0.1-SNAPSHOT.jar /app/project-management-system.jar

EXPOSE 8080

# Command to run the JAR file when the container starts
ENTRYPOINT ["java", "-jar", "project-management-system.jar"]
