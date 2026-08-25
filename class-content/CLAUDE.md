# class-content

College coursework: lecture notes in `theory/`, assigned exercises in
`exercises/`.

## Environment

Devcontainer *Spring Boot - Class Content*, Compose service `class-content`,
Dockerfile stage `base`. Deliberately minimal — JDK 21, Maven, git and curl,
nothing else.

Host ports: application `8082`, debugger `5005`. Inside the container both are
the standard `8081` and `5005`.

The scarcity is the feature. An exercise that only compiles because `jq` or a
database client happened to be installed is an exercise that will not survive
an exam machine. If something here needs a tool, it should declare it in
`pom.xml`, where the requirement is visible and versioned.

## Working here

Each exercise is a self-contained Maven project with its own `pom.xml`. There
is no aggregator POM, so Maven commands must run from inside the exercise
folder, not from `class-content/`:

```
cd exercises/challange-01
mvn test
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
```

Each exercise's own `README.md` explains what that exercise demonstrates.

## Conventions

- **Keep exercises self-contained.** Do not extract shared code between them.
  Repeating a concept by hand is what makes it stick; a shared utility class
  would let the second exercise skip the part worth learning.
- **Add tools as `pom.xml` dependencies and plugins**, never to the Docker
  image.
- **This folder stays minimal.** Exploratory work that needs more tooling
  belongs in `playground/`.
