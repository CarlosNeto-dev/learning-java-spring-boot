# .devcontainer

One devcontainer definition per environment. None of them builds an image of
its own — each attaches to a service already declared in
`docker/docker-compose.yml`, so the devcontainer and the plain
`docker compose up` path always produce the same container.

| Definition | Compose service | Stage | Workspace | Host ports |
| --- | --- | --- | --- | --- |
| `class-content/` | `class-content` | `base` | `/app` | 8082, 5005 |
| `playground/` | `playground` | `full` | `/app` | 8085, 5006 |
| `projects/` | `projects` | `full` | `/app` | 8083, 5007 |

The primary workflow is **Dev Containers: Reopen in Container**. The fallback is
`docker compose -f docker/docker-compose.yml up -d` plus `docker exec`.

## Settings that must not be "cleaned up"

Each of these looks redundant and is not. Reverting any one of them breaks
running the three environments side by side.

- **`"runServices": ["<service>"]`** — a devcontainer attaches to one service,
  but the Dev Containers spec starts *every* service in the Compose file unless
  told otherwise. Without this line, opening one environment launches all
  three.
- **`"shutdownAction": "none"`** — the usual value, `stopCompose`, stops the
  whole Compose project rather than the single attached service. Closing one
  window would kill the other two environments mid-run. Shut down explicitly
  instead: `docker compose -f docker/docker-compose.yml down`.
- **No `forwardPorts`** — Compose already publishes each service on its own
  host ports. Declaring container port 8081 here makes VS Code open a second,
  competing forward, and because every environment uses 8081 internally, all
  three would then contend for host 8081.

## Known limitations

- **git does not work inside the containers.** `workspaceFolder` is `/app`,
  which is a bind mount of a single top-level folder, while `.git` lives at the
  repository root and is not mounted. Source Control shows empty and
  `git status` fails. Commit from the host. Fixing it properly means mounting
  the repository root and pointing `workspaceFolder` at the subfolder.
- **Containers run as root.** Harmless on Docker Desktop for Windows and macOS,
  which translate ownership. On Docker Engine for Linux, files created inside
  the container would end up root-owned on the host.
- **Dev containers have no healthcheck**, so they show a plain `Up` status.
  Only `projects-prod` is health-checked.

## Editing these files

- They are JSONC: comments are allowed, trailing commas are not.
- `dockerComposeFile` paths are relative to the `devcontainer.json` that
  declares them, hence `../../docker/docker-compose.yml`.
- Only `docker-compose.yml` is listed, so `docker-compose.override.yml` (the
  GPU reservation) is **not** merged on the devcontainer path. It applies only
  when running `docker compose` from the `docker/` folder.
- Changing a port means updating `docker/docker-compose.yml`, both `README.md`
  and `README.pt-BR.md`, and the `CLAUDE.md` of the affected folder and of
  `docker/`. The port numbers are documented in several places precisely
  because nothing in the code enforces them.
- This folder is excluded from image builds by `.dockerignore`.
