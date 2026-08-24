# syntax=docker/dockerfile:1
# Multi-stage build. Build context is the project ROOT, not this folder.
#
#   base        minimal: JDK 21 + Maven      -> class-content
#   full        base + diagnostic tooling    -> playground, projects
#   build       compiles the jar (internal)
#   production  lean JRE runtime             -> projects-prod
#
# Ports below are the ones INSIDE the container; every stage uses 8080 for
# the app and 5005 for the debugger. Host ports are set in docker-compose.yml.
#
# Test and lint tools (JUnit, Checkstyle, JaCoCo, SpotBugs) are NOT installed
# here — in Java they are pom.xml dependencies and plugins. Adding them needs
# no image rebuild.

# ---------- base ----------
# Just enough to build and run a Spring Boot app with Maven.
FROM eclipse-temurin:21-jdk AS base
WORKDIR /app
ENV LANG=C.UTF-8 TZ=America/Sao_Paulo
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        maven git curl ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Shared Maven repo, backed by a named volume in docker-compose.yml.
ENV MAVEN_OPTS="-Dmaven.repo.local=/home/mvn-cache"
RUN mkdir -p /home/mvn-cache

# Remote debugging. The JDWP agent ships with the JVM, so this works in every
# stage. Start the app with:
#   ./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
ENV JAVA_DEBUG_OPTS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005"

EXPOSE 8080 5005
# Idle container for a devcontainer to attach to; start the app yourself.
CMD ["sleep", "infinity"]

# ---------- full ----------
# base + tools for inspecting processes, networking, and databases.
FROM base AS full
RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        procps htop lsof \
        netcat-openbsd iputils-ping dnsutils \
        postgresql-client default-mysql-client redis-tools \
        jq httpie tree ripgrep fd-find graphviz \
        less vim nano unzip zip make \
    && rm -rf /var/lib/apt/lists/*

EXPOSE 8080 5005
CMD ["sleep", "infinity"]

# ---------- build ----------
# The only stage that copies source. Prefers the Maven Wrapper when present.
FROM full AS build
ARG APP_DIR=projects
COPY ${APP_DIR}/ ./
RUN if [ -f ./mvnw ]; then \
        chmod +x ./mvnw && ./mvnw -B -ntp clean package; \
    else \
        mvn -B -ntp clean package; \
    fi

# ---------- production ----------
# Ships the jar only. Not a development environment.
FROM eclipse-temurin:21-jre-alpine AS production
WORKDIR /app
RUN apk add --no-cache curl \
    && addgroup -S spring && adduser -S spring -G spring
COPY --from=build --chown=spring:spring /app/target/*.jar app.jar
USER spring

EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
