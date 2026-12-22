FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

RUN useradd --system --uid 10001 --no-create-home appuser

COPY --chown=appuser:appuser target/crud-0.0.1-SNAPSHOT.jar /app/crud.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/crud.jar"]
