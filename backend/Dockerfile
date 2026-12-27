# syntax=docker/dockerfile:1

FROM eclipse-temurin:25-jdk-noble AS build

WORKDIR /workspace

COPY backend/ backend/
COPY openapi/ openapi/

RUN --mount=type=cache,target=/root/.gradle \
    ./backend/gradlew -p backend --no-daemon --console=plain bootJar \
    && find backend/build/libs -maxdepth 1 -type f -name '*.jar' ! -name '*-plain.jar' -exec cp {} /workspace/app.jar \;

FROM eclipse-temurin:25-jre-noble AS runtime

RUN apt-get update \
    && apt-get install --yes --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --gid 10001 lookout \
    && useradd --uid 10001 --gid lookout --home-dir /app --no-create-home --shell /usr/sbin/nologin lookout

WORKDIR /app

COPY --from=build --chown=lookout:lookout /workspace/app.jar /app/app.jar

USER 10001:10001

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/app.jar"]
