# syntax=docker/dockerfile:1

# ---- Build stage: compile and package the application with the Maven wrapper ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace

COPY --chmod=0755 mvnw ./
COPY .mvn/ .mvn/
COPY pom.xml ./
COPY src/ src/

# The cache mount keeps the Maven distribution and dependencies between builds.
RUN --mount=type=cache,target=/root/.m2 \
    ./mvnw -B -q package -DskipTests

# ---- Runtime stage: only the JRE and the application jar ----
FROM eclipse-temurin:21-jre
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --no-create-home app

COPY --from=build /workspace/target/*.jar app.jar

USER app
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
