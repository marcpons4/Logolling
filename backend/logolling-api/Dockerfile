FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src/main src/main
RUN mvn -B -Dmaven.test.skip=true package && cp target/logolling-api-*.jar /logolling-api.jar

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /logolling-api.jar app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-jar", "/app/app.jar"]
