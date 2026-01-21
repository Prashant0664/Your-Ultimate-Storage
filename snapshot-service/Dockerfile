FROM eclipse-temurin:21-jdk
WORKDIR /app
VOLUME /tmp

# Copy the built jar file
COPY snapshot-service/target/*.jar app.jar

# Add JVM arguments for Java 21 compatibility with reflection-heavy libraries
ENTRYPOINT ["java", \
  "--add-opens", "java.base/java.lang=ALL-UNNAMED", \
  "--add-opens", "java.base/java.util=ALL-UNNAMED", \
  "--add-opens", "java.base/java.lang.reflect=ALL-UNNAMED", \
  "-jar", "app.jar"]
