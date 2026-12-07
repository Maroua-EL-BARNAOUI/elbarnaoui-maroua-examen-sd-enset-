# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY . .
ARG MAVEN_CENTRAL_URL=https://repo.maven.apache.org/maven2
RUN --mount=type=cache,target=/root/.m2,sharing=locked \
    mvn -s docker/maven/settings.xml -B -ntp -pl beneficiary-service -am package -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S -G app app
COPY --from=build /build/beneficiary-service/target/beneficiary-service-0.0.1-SNAPSHOT.jar app.jar
USER app
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
