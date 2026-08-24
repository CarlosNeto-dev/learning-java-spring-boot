# docker

Container setup for all three environments. One multi-stage `Dockerfile`; the
stages differ only in how much tooling they install.

| Folder | Service | Stage | Host ports |
| --- | --- | --- | --- |
| `class-content` | `class-content` | `base` | 8082, 5005 |
| `playground` | `playground` | `full` | 8081, 5006 |
| `projects` | `projects` | `full` | 8083, 5007 |
| `projects` (shipped) | `projects-prod` | `production` | 8084 |

```
docker compose up                             # the three dev environments
docker compose --profile prod up projects-prod
docker compose build --no-cache
```

## Things that are easy to get wrong

- The build context is the project **root**, not this folder. `COPY` paths in
  the Dockerfile are relative to the root.
- Inside a container every service uses `8080` and `5005`. The distinct host
  ports exist only so all three can run at once. Healthchecks run inside the
  container, so they must target `8080`.
- Dev containers idle on `sleep infinity` and report `unhealthy` until you
  start an app. Nothing uses `depends_on: service_healthy`, so this is
  informational.
- `docker-compose.override.yml` is merged automatically by that exact
  filename. It only reserves a GPU; harmless without one.
- Test and lint tooling belongs in each project's `pom.xml`, not in the image.
