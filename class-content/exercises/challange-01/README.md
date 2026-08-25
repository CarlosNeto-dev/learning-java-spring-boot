# 🎮 Games API

**Challenge 01 — a first REST API with Spring Boot.**

Three endpoints serving a hardcoded list of games. The point of the exercise is
not the data: it is watching Spring build objects and produce JSON without
being told how.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)

**English** · [Português 🇧🇷](README.pt-BR.md)



---

## 📚 Table of contents

- [What this project is](#-what-this-project-is)
- [Running it](#-running-it)
- [Endpoints](#-endpoints)
- [Trying it out](#-trying-it-out)
- [What the code shows](#-what-the-code-shows)
- [Project layout](#-project-layout)

---



## 🎯 What this project is

A read-only REST API. There is no database, no persistence layer and no service
class — the four games live in a `List` inside the controller. Everything that
would normally hide the framework's behaviour has been left out, so what remains
is visible.

Two ideas are worth taking away from it, and both are answered in
[What the code shows](#-what-the-code-shows):

1. The controller is never instantiated with `new`, yet it exists.
2. Nothing in the code converts a Java object to JSON, yet JSON comes out.

---



## 🚀 Running it

This exercise belongs to `class-content/`, so it runs in the **class-content**
environment — Dockerfile stage `base`, host port `8082`.

**With Dev Containers** (the normal path). Reopen the repository in the
*Spring Boot - Class Content* container, then:

```bash
cd exercises/challange-01
mvn spring-boot:run
```

**With plain Docker Compose**, from the repository root:

```bash
docker compose -f docker/docker-compose.yml up -d class-content
docker exec -it learning-spring-boot-class-content bash
cd /app/exercises/challange-01
mvn spring-boot:run
```

> **⚠️ Two different port numbers, one application**
>
> The application always listens on **8081**, because that is what
> `application.properties` sets and that number is *inside* the container.
> Docker publishes it on the host as **8082**, a mapping declared only in
> `docker/docker-compose.yml`.
>
> So the address depends on where the request comes from: `curl` running inside
> the container uses `8081`, and a browser or `curl` on the host machine uses
> `8082`. The other environments use different host ports for the same reason —
> it is what lets all three run at once.

---



## 🔌 Endpoints


| #   | Route            | Returns                | Java type                 |
| --- | ---------------- | ---------------------- | ------------------------- |
| 1   | `GET /bem-vindo` | A plain-text greeting  | `String`                  |
| 2   | `GET /destaque`  | A single featured game | `Jogo` → JSON object      |
| 3   | `GET /jogos`     | The full catalogue     | `List<Jogo>` → JSON array |


The `Jogo` record has five components: `nome`, `categoria`, `dificuldade`,
`possuiMultiplayer` and `tempoConclusao`.

---



## 🧪 Trying it out

From the **host machine**:

```bash
curl http://localhost:8082/bem-vindo
curl -i http://localhost:8082/destaque
curl -i http://localhost:8082/jogos
```

From **inside the container**, swap `8082` for `8081`. The `-i` flag prints the
response headers, which is where `Content-Type: application/json` shows up —
useful evidence for the second question below.



`GET /bem-vindo` — a `String` return value, sent as the response body

![Response of GET /bem-vindo](docs/screenshot-1.png)

`GET /destaque` — one record, serialised into a JSON object

![Response of GET /destaque](docs/screenshot-2.png)

`GET /jogos` — the list, serialised into a JSON array

![Response of GET /jogos](docs/screenshot-3.png)



---



## 💡 What the code shows



### Nobody writes `new JogoController()`. So who creates it, and when?

Spring does, at startup — the moment the log prints
`Started JogosApplication in X seconds`.

During startup Spring scans the project's classes looking for annotations. It
finds `JogoController` marked with `@RestController`, and creates an instance of
it on its own. From then on it keeps that object and calls its methods to answer
HTTP requests.

Handing the job of creating objects to the framework, instead of writing `new`
yourself, is called **Inversion of Control** (IoC). An object created this way is
a **bean**.

### No line of code converts an object into JSON. How does Spring know?

Two separate mechanisms combine.

`@RestController` tells Spring that whatever a method returns is the response
**body** itself, rather than the name of an HTML page to render.

The actual conversion is done by **Jackson**, a library that ships inside
`spring-boot-starter-web`. It runs automatically over each return value, and it
handles more than plain strings and numbers — `tempoConclusao` is a
`java.time.Duration`, and it arrives in the JSON as `"PT50H"`, the ISO 8601
format for a duration. Nothing in this project asks for that formatting, which
is the clearest proof the conversion belongs entirely to Jackson.

---



## 📁 Project layout

```
challange-01/
├── pom.xml                      # spring-boot-starter-web, devtools, starter-test
├── docs/                        # screenshots used by this README
└── src/main/
    ├── java/br/edu/faculdade/jogos/
    │   ├── JogosApplication.java   # @SpringBootApplication — the entry point
    │   ├── JogoController.java     # @RestController — the three routes
    │   └── Jogo.java               # record — the data shape
    └── resources/
        └── application.properties  # app name and the container-internal port
```

`Jogo` is a `record`, not a class: five components, no getters, no constructor,
no `equals`. Jackson reads records natively, so nothing extra is needed to
serialise one.