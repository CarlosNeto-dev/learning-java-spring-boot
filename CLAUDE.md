# learning-spring-boot

Spring Boot study repository, split into three isolated environments. Each
top-level folder is a separate devcontainer with its own port range, so all
three can run at the same time.

| Folder | Purpose | Tooling | Host ports |
| --- | --- | --- | --- |
| `class-content/` | Coursework: `theory/` and `exercises/` | minimal | 8082, 5005 |
| `playground/` | Personal experiments | full | 8081, 5006 |
| `projects/` | The graded college project | full | 8083, 5007 |
| `docker/` | Dockerfile and compose for all three | — | — |
| `.devcontainer/` | One devcontainer definition per environment | — | — |

Java 21, Maven, Spring Boot. Each folder has its own `CLAUDE.md` with details.

## Getting started

Open the repository in VS Code and reopen in one of the three devcontainers,
or start them by hand:

```
docker compose -f docker/docker-compose.yml up
```

The containers idle; start an app from inside the one you attached to:

```
./mvnw spring-boot:run
```

## Conventions

- Inside a container every app listens on `8080` and the debugger on `5005`.
  The differing host ports are mapped in `docker/docker-compose.yml` only —
  no Java configuration references them.
- Test and analysis tooling (JUnit, Checkstyle, JaCoCo, SpotBugs) goes in each
  project's `pom.xml`. Nothing Java-specific is installed into the image
  beyond the JDK and Maven.
- Debugging needs no setup: JDWP ships with the JVM. Start with
  `-Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"` and attach to the host
  debug port for that folder.
