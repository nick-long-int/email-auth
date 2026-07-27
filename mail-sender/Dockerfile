FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/*.jar sender.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "sender.jar"]