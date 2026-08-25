# projects

The graded Spring Boot project for college. This is the only folder whose
contents get submitted, which is why it is the one that has to stay clean.

## Environment

Devcontainer *Spring Boot - Projects*, Compose service `projects`, Dockerfile
stage `full` — the same tooling as `playground`.

Host ports: application `8083`, debugger `5007`. Inside the container, `8081`
and `5005`.

## Working here

```
mvn test
mvn verify                  # tests plus any configured lint and coverage
mvn spring-boot:run
mvn spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
```

## The production image

A second Compose service builds this folder the way it would actually ship:
compiled during the image build, then copied into a bare JRE with no Maven, no
JDK and no source, running as a non-root user.

```
docker compose -f ../docker/docker-compose.yml --profile prod up projects-prod
```

It serves on host port `8084`. Because it compiles at build time, it only works
once this folder has a valid `pom.xml` — which is why it sits behind the `prod`
profile instead of starting with the rest.

Running it occasionally is worth the trouble: it is the only check that the
project builds from nothing, rather than from a container that has been alive
and accumulating state for a week.

## Conventions

- **Commit only code that compiles and passes `mvn test`.**
- **Add test and analysis tooling as `pom.xml` plugins**, not to the Docker
  image, so a grader who clones the repository gets the same checks.
- **A front-end reaches this API through the host port**, `8083` in
  development — not `8081`. The browser runs on the host machine and knows
  nothing about container-internal ports, so CORS configuration must allow
  `http://localhost:8083`. Allowing `8081` is the most common mistake here and
  produces a CORS error that looks like a server bug.
