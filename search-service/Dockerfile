## Add --platform=linux/arm64
#FROM --platform=linux/arm64 maven:3.9.6-amazoncorretto-21 AS build
#WORKDIR /build
#
#COPY common-project-lib /build/common-project-lib
#RUN mvn -f /build/common-project-lib/pom.xml clean install
#
#COPY search-service /build/search-service
#RUN mvn -f /build/search-service/pom.xml clean package -DskipTests
#
#FROM --platform=linux/arm64 eclipse-temurin:21-jdk-jammy
#WORKDIR /app
#COPY --from=build /build/search-service/target/*.jar app.jar
#EXPOSE 8084
#ENTRYPOINT ["java", "-jar", "app.jar"]
# Use a lightweight JDK 21 runtime
FROM eclipse-temurin:21-jdk-jammy

# Create a directory for the app
WORKDIR /app
VOLUME /tmp
# Now target becomes /app/app.jar
COPY search-service/target/*.jar app.jar

# Expose the port the search-service runs on
EXPOSE 8084

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]
