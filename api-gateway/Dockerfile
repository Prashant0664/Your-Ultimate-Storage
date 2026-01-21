FROM eclipse-temurin:21-jdk
WORKDIR /app
VOLUME /tmp

# Now target becomes /app/app.jar
COPY api-gateway/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]