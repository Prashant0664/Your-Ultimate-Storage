## Remove the --platform flag
#FROM maven:3.9.6-amazoncorretto-21 AS build
#WORKDIR /build
#
#COPY common-project-lib /build/common-project-lib
## We add -DskipTests to speed up the build and avoid SIGILL during tests
#RUN mvn -f /build/common-project-lib/pom.xml clean install -DskipTests
#
#COPY coordinator-service /build/coordinator-service
#RUN mvn -f /build/coordinator-service/pom.xml clean package -DskipTests
#
#FROM eclipse-temurin:21-jdk
#WORKDIR /app
#COPY --from=build /build/coordinator-service/target/*.jar app.jar
#ENTRYPOINT ["java","-jar","app.jar"]
FROM eclipse-temurin:21-jdk
WORKDIR /app
VOLUME /tmp

# Now target becomes /app/app.jar
COPY coordinator-service/target/*.jar app.jar

# Add JVM arguments to open modules for Orika mapper (required for Java 21)
ENTRYPOINT ["java", \
  "--add-opens", "java.base/java.lang=ALL-UNNAMED", \
  "--add-opens", "java.base/java.util=ALL-UNNAMED", \
  "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED", \
  "-jar", "app.jar"]