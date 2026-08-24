# class-content

College coursework: lecture notes in `theory/`, assigned exercises in `exercises/`.

## Environment

Devcontainer `Spring Boot - Class Content`, compose service `class-content`,
Dockerfile stage `base`. Deliberately minimal — JDK 21, Maven, git, curl only.

Host ports: app `8082`, debugger `5005`. Inside the container both are the
standard `8080` and `5005`.

## Working here

Each exercise is its own Maven project with its own `pom.xml`; there is no
aggregator POM at the root. Run commands from inside the exercise folder:

```
./mvnw test
./mvnw spring-boot:run
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
```

## Conventions

- Keep exercises self-contained. Do not share code between them — repeating a
  concept is the point.
- Add tools as `pom.xml` dependencies and plugins, not to the Docker image.
- This folder stays minimal on purpose. Exploratory work goes in `playground/`.
