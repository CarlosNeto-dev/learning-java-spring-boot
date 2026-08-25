# What this changes

<!-- One or two sentences. What is different after merging, and why. -->

Closes #

## Environments touched

<!-- The three environments share one Dockerfile and one Compose file, so a
     change aimed at one can reach all of them. Tick everything affected. -->

- [ ] `class-content/` — host 8082
- [ ] `playground/` — host 8085
- [ ] `projects/` — host 8083
- [ ] `docker/` — Dockerfile or Compose (affects all three)
- [ ] `.devcontainer/`
- [ ] Documentation only

## How it was verified

<!-- Say what was actually run, not what should work. Paste the commands. -->

```
```

## Checklist

- [ ] `mvn clean package` passes in every affected Maven project
- [ ] The application was started and its endpoints checked from the **host**
      port, not only from inside the container
- [ ] No host port collides with another environment (8082 · 8083 · 8084 · 8085)
- [ ] No Java code or `application.properties` hardcodes a host port — inside a
      container the app always listens on **8081**
- [ ] Test and analysis tooling was added to `pom.xml`, not to the Docker image
- [ ] Documentation updated where it went stale

> **Changing a port?**
>
> The numbers live in `docker/docker-compose.yml`, in the `EXPOSE` lines of
> `docker/Dockerfile`, in the production healthcheck, in the comments of each
> `devcontainer.json`, in both READMEs and in the `CLAUDE.md` of the affected
> folder and of `docker/`. Nothing enforces agreement between them, so they
> have to be updated together.
