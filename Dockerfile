FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /workspace

COPY pom.xml .
RUN mvn -B -q -DskipTests dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package \
 && mv target/*.jar app.jar

FROM eclipse-temurin:21-jre-jammy

ARG APP_UID=10001
ARG APP_GID=10001

RUN groupadd -g ${APP_GID} appgrp \
 && useradd -u ${APP_UID} -g appgrp -m appuser

WORKDIR /app

RUN mkdir -p /app/logs /tmp \
 && chown -R appuser:appgrp /app /tmp \
 && chmod 755 /app

COPY --from=build /workspace/app.jar app.jar
ENV SERVER_PORT=8080 \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=70 -XX:+UseG1GC -XX:+ExitOnOutOfMemoryError -Djava.io.tmpdir=/tmp -Duser.home=/home/appuser" \
    HOME=/home/appuser

EXPOSE 8080

USER appuser
ENTRYPOINT ["java","-jar","/app/app.jar"]
