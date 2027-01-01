# Packages the jar built by ./gradlew bootJar.
FROM eclipse-temurin:21-jre-alpine
RUN adduser -S -H oms
USER oms
COPY build/libs/*-SNAPSHOT.jar /app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
