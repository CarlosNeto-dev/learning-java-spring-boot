# docker

The container setup for all three environments: one multi-stage `Dockerfile`
and one Compose file. The stages differ only in how much tooling they install.

| Folder | Service | Stage | Host ports |
| --- | --- | --- | --- |
| `class-content` | `class-content` | `base` | 8082, 5005 |
| `playground` | `playground` | `full` | 8085, 5006 |
| `projects` | `projects` | `full` | 8083, 5007 |
| `projects` (shipped) | `projects-prod` | `production` | 8084 |

```
docker compose up -d                            # the three dev environments
docker compose --profile prod up projects-prod  # the shipped image
docker compose build --no-cache
```

## How the stages relate

`full` is built `FROM base`, and `build` is built `FROM full`, so each stage
inherits everything the previous one installed. Only `production` starts over,
`FROM eclipse-temurin:21-jre-alpine` — a fresh, minimal runtime that receives
nothing but the compiled jar.

That is the whole point of a multi-stage build: the machine that compiles the
code and the machine that runs it are different images. Maven, the JDK and the
source never reach the shipped one.

## Things that are easy to get wrong

- **The build context is the project root, not this folder.** `COPY` paths in
  the Dockerfile are relative to the root, which is why the Compose file says
  `context: ..`.
- **Inside a container every service uses `8081` and `5005`.** The distinct
  host ports exist only so all three can run at once. Never move that
  distinction into Java configuration.
- **Only `projects-prod` has a healthcheck.** It runs inside the container, so
  it targets `8081`, never a host port. The dev services deliberately have
  none: they idle on `sleep infinity`, so a healthcheck would report
  `unhealthy` forever and teach the reader to ignore container status.
- **The healthcheck fallback drops `curl -f` on purpose.** Without
  `spring-boot-starter-actuator` there is no `/actuator/health`, and `-f` makes
  curl fail on a 404 — which would mark a perfectly working application
  unhealthy. A 404 still proves Tomcat is answering.
- **`docker-compose.override.yml` is merged automatically** by virtue of that
  exact filename, but only when running `docker compose` from this folder. It
  reserves an NVIDIA GPU and is inert without one. The devcontainers list only
  `docker-compose.yml`, so they never see it.
- **Test and lint tooling belongs in each project's `pom.xml`**, not in the
  image.
