# playground

Personal experiments, unrelated to coursework and to the graded project.
Scratch space — nothing here is expected to be finished or maintained.

## Environment

Devcontainer *Spring Boot - Playground*, Compose service `playground`,
Dockerfile stage `full`. Includes database clients (`psql`, `mysql`,
`redis-cli`), network tools (`nc`, `dig`, `ping`), `jq`, `httpie`, `ripgrep`,
`tree` and editors.

Host ports: application `8085`, debugger `5006`. Inside the container, `8081`
and `5005`.

## Working here

For a question about the language rather than about Spring, skip the project
scaffolding entirely and use the JDK's REPL:

```
jshell
```

It evaluates expressions one at a time, with no `pom.xml`, no `main` method and
no build step — the fastest way to check what a `Duration` or a `record`
actually does.

For anything that needs to serve HTTP, create one Maven project per experiment
in its own subfolder.

## Conventions

- **Throwaway code is fine here.** Do not refactor for reuse; this folder is
  not a library.
- **Nothing here is a dependency of anything else.** If an experiment turns out
  to matter, move it to `projects/` or rewrite it as an exercise in
  `class-content/` rather than importing it from where it sits.
