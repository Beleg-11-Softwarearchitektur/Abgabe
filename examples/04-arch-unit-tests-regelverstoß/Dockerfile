FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package \
    && if mvn -B -Dtest=CampusBikeArchitectureTest test; then \
        echo "Architecture tests passed; the image will not be built." >&2; \
        exit 1; \
    else \
        grep -Eq '<testsuite[^>]*(failures="[1-9][0-9]*"|errors="[1-9][0-9]*")' \
            target/surefire-reports/TEST-de.campusbike.architecture.CampusBikeArchitectureTest.xml \
        || { echo "Architecture test did not report a test failure; refusing to build the image." >&2; exit 1; }; \
    fi

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S campusbike && adduser -S -G campusbike campusbike
COPY --from=build --chown=campusbike:campusbike /workspace/target/campusbike-1.0-SNAPSHOT.jar /app/campusbike.jar
USER campusbike
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/campusbike.jar"]
