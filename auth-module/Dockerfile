FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar auth.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "auth.jar"]
