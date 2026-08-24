# playground

Personal experiments, unrelated to coursework or the graded project. Scratch
space — nothing here is expected to be finished or maintained.

## Environment

Devcontainer `Spring Boot - Playground`, compose service `playground`,
Dockerfile stage `full`. Includes database clients (`psql`, `mysql`,
`redis-cli`), network tools, `jq`, `httpie`, `ripgrep`.

Host ports: app `8081`, debugger `5006`. Inside the container, `8080` and `5005`.

## Working here

For quick language questions, skip the project scaffolding and use the JDK REPL:

```
jshell
```

For a real app, one Maven project per experiment, in its own subfolder.

## Conventions

- Throwaway code is fine here. Do not refactor for reuse.
- Anything that turns out to matter should be moved to `projects/` or
  rewritten as an exercise in `class-content/`.
