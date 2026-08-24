# .devcontainer

One devcontainer definition per environment. All three attach to a service in
`docker/docker-compose.yml` rather than building an image of their own.

| Definition | Compose service | Stage | Workspace | Host ports |
| --- | --- | --- | --- | --- |
| `class-content/` | `class-content` | `base` | `/app` | 8082, 5005 |
| `playground/` | `playground` | `full` | `/app` | 8081, 5006 |
| `projects/` | `projects` | `full` | `/app` | 8083, 5007 |

Primary workflow is **Dev Containers: Reopen in Container**. The fallback is
`docker compose -f docker/docker-compose.yml up -d` plus `docker exec`.

## Settings that must not be "cleaned up"

Each one is load-bearing. Reverting any of them breaks running the three
environments side by side.

- **`"runServices": ["<service>"]`** — without it the Dev Containers spec
  starts *every* service in the compose file, so opening one environment
  launches all three.
- **`"shutdownAction": "none"`** — the alternative, `stopCompose`, stops the
  whole Compose project, not just this service. Closing one window would kill
  the other two environments mid-run. Shut down explicitly instead:
  `docker compose -f docker/docker-compose.yml down`.
- **No `forwardPorts`** — Compose already publishes each service on its own
  host ports. Declaring container port 8080 here makes VS Code open a second,
  competing forward, and all three environments then contend for host 8080.

## Known limitations

- **git does not work inside the containers.** `workspaceFolder` is `/app`,
  which is a bind mount of a single top-level folder; `.git` lives at the
  repository root and is not mounted. Source Control shows empty and
  `git status` fails inside the container. Commit from the host. Fixing this
  means mounting the repo root and pointing `workspaceFolder` at the subfolder.
- **Containers run as root.** Harmless on Docker Desktop for Windows and macOS.
  On Docker Engine for Linux, files created inside the container would be
  root-owned on the host.
- Containers idle on `sleep infinity` and report `unhealthy` until an app is
  started inside them. Expected — nothing uses `depends_on: service_healthy`.

## Editing these files

- They are JSONC: comments are allowed, trailing commas are not.
- `dockerComposeFile` paths are relative to the `devcontainer.json` that
  declares them (`../../docker/docker-compose.yml`).
- Only `docker-compose.yml` is listed, so `docker-compose.override.yml` (the
  GPU reservation) is **not** merged in the devcontainer path — it applies only
  when running `docker compose` from the `docker/` folder.
- Changing ports means updating `docker/docker-compose.yml`, both `README.md`
  and `README.pt-BR.md`, and the `CLAUDE.md` in the affected folder and in
  `docker/`.
- This folder is excluded from image builds by `.dockerignore`.
