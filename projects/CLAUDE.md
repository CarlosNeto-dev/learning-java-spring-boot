# projects

The graded Spring Boot project for college. This is the only folder holding
work that gets submitted, so it is the one that needs to stay clean.

## Environment

Devcontainer `Spring Boot - Projects`, compose service `projects`, Dockerfile
stage `full` — same tooling as `playground`.

Host ports: app `8083`, debugger `5007`. Inside the container, `8080` and `5005`.

## Working here

```
./mvnw test
./mvnw verify                 # tests plus any configured lint and coverage
./mvnw spring-boot:run
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
```

Build and run the production image — lean JRE, no build tools, non-root:

```
docker compose -f ../docker/docker-compose.yml --profile prod up projects-prod
```

It serves on host port `8084` and compiles during the image build, so it needs
a working `pom.xml` here.

## Conventions

- Commit only code that compiles and passes `./mvnw test`.
- Add test and analysis tooling as `pom.xml` plugins, not to the Docker image.
- A front-end calls this API through the host port (`8083` in dev), so CORS
  config must allow that origin, not `8080`.
