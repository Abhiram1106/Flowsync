FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -DskipTests package
RUN cp target/flowsync-backend.jar application.jar && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S flowsync && adduser -S -G flowsync flowsync
WORKDIR /application
COPY --from=build --chown=flowsync:flowsync /build/extracted/dependencies/ ./
COPY --from=build --chown=flowsync:flowsync /build/extracted/spring-boot-loader/ ./
COPY --from=build --chown=flowsync:flowsync /build/extracted/snapshot-dependencies/ ./
COPY --from=build --chown=flowsync:flowsync /build/extracted/application/ ./
USER flowsync
EXPOSE 8080
HEALTHCHECK --interval=20s --timeout=5s --start-period=90s --retries=5 CMD wget -q -O /dev/null http://127.0.0.1:8080/api/health || exit 1
ENTRYPOINT ["java","-XX:MaxRAMPercentage=70.0","-jar","application.jar"]

