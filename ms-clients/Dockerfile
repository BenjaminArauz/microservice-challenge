# ---------- Stage 1: Compile ----------
FROM eclipse-temurin:17-jdk AS build
WORKDIR /app

# Copy first the minimum to cache Maven dependencies
COPY .mvn .mvn
COPY mvnw pom.xml ./
# Avoid issues if mvnw was saved with Windows line endings (CRLF)
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B -q dependency:go-offline || true

COPY src src
RUN ./mvnw -B -q package -DskipTests

# ---------- Stage 2: Final image ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

# curl se usa solo para el healthcheck
RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system app && useradd --system --gid app app

COPY --from=build /app/target/*.jar app.jar
USER app

EXPOSE 8081
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
