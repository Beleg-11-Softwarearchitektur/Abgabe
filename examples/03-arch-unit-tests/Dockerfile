FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S campusbike && adduser -S -G campusbike campusbike
COPY --from=build --chown=campusbike:campusbike /workspace/target/campusbike-1.0-SNAPSHOT.jar /app/campusbike.jar
USER campusbike
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/campusbike.jar"]
