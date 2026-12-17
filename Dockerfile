FROM openjdk:26-ea-jdk-slim

WORKDIR /app

COPY target/pelanggan-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8082

ENTRYPOINT ["java", "-jar", "app.jar"]