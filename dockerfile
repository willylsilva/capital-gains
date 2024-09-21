FROM openjdk:21-jdk-slim

WORKDIR /app

COPY target/gains*.jar /app/gains.jar

ENTRYPOINT ["java", "-jar", "gains.jar"]
