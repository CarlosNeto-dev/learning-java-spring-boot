<div align="center">

# 🍃 learning-spring-boot

**Three isolated Spring Boot environments, one repository.**

Coursework, personal experiments and the graded project — each in its own
container, on its own ports, running side by side without ever clashing.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Dev Containers](https://img.shields.io/badge/Dev%20Containers-ready-007ACC?logo=visualstudiocode&logoColor=white)

**English** · [Português 🇧🇷](README.pt-BR.md)

</div>

---

## 📚 Table of contents

- [Why three environments](#-why-three-environments)
- [Repository layout](#-repository-layout)
- [Ports](#-ports)
- [Requirements](#-requirements)
- [Quick start](#-quick-start)
- [Everyday commands](#-everyday-commands)
- [Debugging](#-debugging)
- [Testing and code quality](#-testing-and-code-quality)
- [Production image](#-production-image)
- [How the Docker setup works](#-how-the-docker-setup-works)
- [Troubleshooting](#-troubleshooting)
- [FAQ](#-faq)

---

## 🎯 Why three environments

Study code, assignments and a graded project have different needs. Mixing them
in one workspace means the graded project drowns in scratch files, and a broken
experiment can take down the thing being submitted.

So each lives in its own container:

| | Folder | What goes here | Tooling |
| :-: | --- | --- | --- |
| 🎓 | `class-content/` | Lecture notes and assigned exercises | **minimal** |
| 🧪 | `playground/` | Personal research, outside coursework | **full** |
| 🚀 | `projects/` | The graded college project | **full** |

**Minimal** is JDK 21, Maven, git and curl — nothing more, so nothing distracts
from the exercise.

**Full** adds database clients (`psql`, `mysql`, `redis-cli`), network tools
(`netcat`, `dig`, `ping`), `jq`, `httpie`, `ripgrep`, `tree`, `graphviz` and
editors.

---

## 📂 Repository layout

```
learning-spring-boot/
│
├── 🎓 class-content/          Minimal environment
│   ├── theory/                Lecture notes and reference material
│   └── exercises/             One Maven project per assignment
│
├── 🧪 playground/             Full environment — throwaway experiments
│
├── 🚀 projects/               Full environment — the graded project
│
├── 🐳 docker/
│   ├── Dockerfile             Multi-stage: base · full · build · production
│   ├── docker-compose.yml     The three dev services + the production one
│   └── docker-compose.override.yml   Optional NVIDIA GPU reservation
│
└── ⚙️  .devcontainer/
    ├── class-content/         One devcontainer definition per environment
    ├── playground/
    └── projects/
```

Every folder also carries a `CLAUDE.md` with instructions specific to it.

---

## 🔌 Ports

| | Environment | App | Debugger | Docker stage |
| :-: | --- | :-: | :-: | --- |
| 🧪 | playground | **8081** | 5006 | `full` |
| 🎓 | class-content | **8082** | 5005 | `base` |
| 🚀 | projects | **8083** | 5007 | `full` |
| 📦 | projects (production image) | **8084** | — | `production` |

> **⚠️ Host ports vs. container ports**
>
> Those are ports on **your machine**. Inside every container the app always
> listens on `8080` and the debugger on `5005`. Nothing in the Java code or in
> `application.properties` mentions 8081/8082/8083 — the remap exists purely so
> all three can run at once, and is defined only in `docker-compose.yml`.
>
> The one place the host port matters is a **front-end**: the browser runs on
> your machine, so `fetch` calls and the API's CORS config must use the host
> port, not 8080.

---

## 🛠 Requirements

- 🐳 **Docker** — Docker Desktop on Windows or macOS, Docker Engine on Linux
- 💻 **VS Code** with the [Dev Containers](https://marketplace.visualstudio.com/items?itemName=ms-vscode-remote.remote-containers)
  extension, for the devcontainer workflow

Nothing else. Java and Maven live inside the containers — no local JDK needed.

---

## 🚀 Quick start

### Option A — VS Code Dev Containers (recommended)

1. Open the repository in VS Code
2. Run **Dev Containers: Reopen in Container** from the command palette
   (<kbd>F1</kbd>)
3. Pick the environment you want to work in
4. In the container terminal, start the app:

```bash
./mvnw spring-boot:run
```

The Java extensions and the Maven cache come preconfigured.

### Option B — plain Docker Compose

```bash
# Start all three dev environments
docker compose -f docker/docker-compose.yml up -d

# Open a shell in one of them
docker exec -it learning-spring-boot-projects bash

# Then, inside:
./mvnw spring-boot:run
```

> **💡 Nothing starts by itself**
>
> Containers **idle on purpose** — they do not launch an app on their own, so
> you decide when something starts. Until you do, they report `unhealthy`.
> That is expected, not a failure.
>
> Closing a devcontainer window also leaves the containers running, so the
> other environments are not disturbed. Stop everything with
> `docker compose -f docker/docker-compose.yml down`.

---

## 🧰 Everyday commands

Run these **inside** a container, from the folder holding the `pom.xml`:

| Command | What it does |
| --- | --- |
| `./mvnw spring-boot:run` | Start the app on port 8080 (container-side) |
| `./mvnw test` | Run unit tests |
| `./mvnw verify` | Tests plus configured lint and coverage |
| `./mvnw clean package` | Build the jar into `target/` |
| `./mvnw dependency:tree` | Inspect the dependency graph |
| `jshell` | Java REPL — quick experiments with no project |

From **your machine**:

| Command | What it does |
| --- | --- |
| `docker compose -f docker/docker-compose.yml up -d` | Start all environments |
| `docker compose -f docker/docker-compose.yml down` | Stop them |
| `docker compose -f docker/docker-compose.yml build --no-cache` | Rebuild images from scratch |
| `docker compose -f docker/docker-compose.yml logs -f projects` | Follow one service's logs |
| `docker ps` | See status and health of every container |

---

## 🐞 Debugging

No installation needed — the **JDWP agent ships with the JVM**, so remote
debugging works in every environment, including the minimal one. This is unlike
Python, where you would `pip install debugpy` first.

Start the app with the debug flag:

```bash
./mvnw spring-boot:run -Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"
```

`$JAVA_DEBUG_OPTS` is preset in the image and opens port 5005 inside the
container. Then attach your IDE to the **host** debug port for that folder:

```jsonc
// .vscode/launch.json — adjust the port per environment
{
  "type": "java",
  "name": "Attach to container",
  "request": "attach",
  "hostName": "localhost",
  "port": 5007        // 5005 class-content · 5006 playground · 5007 projects
}
```

Also available inside any container, straight from the JDK:

| Tool | Use |
| --- | --- |
| `jdb` | Command-line debugger |
| `jstack <pid>` | Thread dump — find deadlocks |
| `jmap <pid>` | Heap dump — chase memory leaks |
| `jcmd <pid> Thread.print` | Live JVM commands |
| `jfr` | Java Flight Recorder — profiling |

---

## ✅ Testing and code quality

Java has **no system-installed equivalent** of `pytest` or `pylint`. The tools
are Maven dependencies and plugins declared per project, which means adding
them never requires rebuilding the Docker image.

| Role | Java tool | Python analogue | Declared in |
| --- | --- | --- | --- |
| Test runner | JUnit 5 | pytest | `<dependencies>` |
| Assertions / mocks | AssertJ, Mockito | — | bundled with the starter |
| Controller tests | MockMvc | — | bundled with the starter |
| Real DBs in tests | Testcontainers | — | `<dependencies>` |
| Style | Checkstyle | pylint | `<plugins>` |
| Static analysis | SpotBugs, PMD | pylint | `<plugins>` |
| Coverage | JaCoCo | coverage.py | `<plugins>` |

JUnit, AssertJ, Mockito and MockMvc all arrive together through a single
dependency:

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-test</artifactId>
  <scope>test</scope>
</dependency>
```

```bash
./mvnw test      # unit tests only
./mvnw verify    # tests + lint + coverage
```

---

## 📦 Production image

`projects/` can also be built as a lean runtime image, for when the graded
project has to be delivered or deployed:

- 🪶 **JRE only, Alpine based** — no Maven, no git, no compiler
- 🔒 **Non-root user**
- ⚡ **Starts the jar directly** via `ENTRYPOINT`, no build step at runtime
- 🧠 `-XX:MaxRAMPercentage=75.0`, so the JVM respects the container's memory limit

It compiles during the image build, so it needs a working `pom.xml` in
`projects/` first. Until then it stays behind a Compose profile and is skipped
by a plain `up`:

```bash
docker compose -f docker/docker-compose.yml --profile prod up projects-prod
```

Served on host port **8084**, and it is the only service that becomes `healthy`
without you starting anything.

---

## 🐳 How the Docker setup works

One multi-stage `Dockerfile` produces every image. The stages inherit from each
other, so the JDK is installed once and shared:

```
base ──────────► full ──────────► build ──────────► production
JDK 21           + db clients      copies source     JRE only
Maven, git       + net tools       runs the build    non-root
curl             + jq, httpie…     (internal)        runs the jar

   ▲                  ▲                                  ▲
   │                  │                                  │
class-content   playground, projects                projects-prod
```

Two details worth knowing before editing anything:

- 📁 The **build context is the project root**, not `docker/`. `COPY` paths in
  the Dockerfile are relative to the root.
- 🔁 `docker-compose.override.yml` is merged **automatically** by that exact
  filename. It only reserves an NVIDIA GPU and is inert without one. Skip it
  with `docker compose -f docker/docker-compose.yml up`.

---

## 🔧 Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| Container shows `unhealthy` | No app running yet — the containers idle by design | Start it: `./mvnw spring-boot:run` |
| `port is already allocated` | Something on the host already uses 8081–8084 | Free the port, or change the host side in `docker-compose.yml` |
| `./mvnw: Permission denied` | Wrapper lost its executable bit | `chmod +x mvnw` |
| `./mvnw: not found` | Project has no Maven Wrapper | Use `mvn` — it is installed in every image |
| Debugger will not attach | App started without the debug flag | Restart with `-Dspring-boot.run.jvmArguments="$JAVA_DEBUG_OPTS"` |
| Maven re-downloads everything | The `maven-cache` volume was removed | Normal on first run; it repopulates |
| Front-end gets a CORS error | CORS allows 8080 instead of the host port | Allow `http://localhost:8083` (or the relevant host port) |

---

## ❓ FAQ

<details>
<summary><b>Why different host ports instead of 8080 everywhere?</b></summary>

Two processes cannot bind the same host port. With all three mapped to
`8080:8080`, only one could run at a time and the others would fail with *port
is already allocated*. Splitting the host side lets you run an exercise and
your own version of it side by side — while inside the containers everything
stays on the canonical 8080.
</details>

<details>
<summary><b>Why one Dockerfile instead of one per folder?</b></summary>

All three environments are Java 21 + Spring Boot; they differ only in how much
tooling is installed. Multi-stage handles exactly that: the JDK layer is built
once and shared, and there is no risk of three files drifting to different Java
versions. Splitting only makes sense when the runtimes genuinely diverge.
</details>

<details>
<summary><b>Why isn't Checkstyle or JUnit installed in the image?</b></summary>

In Java they cannot be. There is no `apt install junit` that a build would use
— they are artifacts Maven resolves from a `pom.xml`. Keeping them there means
adding a tool is a one-line edit with no image rebuild.
</details>

<details>
<summary><b>Why does class-content get a debug port if it is the "minimal" environment?</b></summary>

Because debugging costs nothing to include: JDWP is part of the JVM, not an
add-on. And coursework exercises are exactly where stepping through a
breakpoint teaches the most.
</details>

<details>
<summary><b>Do I need Java installed on my machine?</b></summary>

No. The JDK, Maven and every tool live inside the containers. Docker is the
only requirement.
</details>
