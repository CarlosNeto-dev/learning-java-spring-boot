# 🎮 API de Jogos

**Desafio 01 — a primeira API REST com Spring Boot.**

Três rotas servindo uma lista fixa de jogos. O objetivo do exercício não são os
dados: é observar o Spring criar objetos e produzir JSON sem que ninguém tenha
dito como.

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.0-6DB33F?logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?logo=apachemaven&logoColor=white)

[English 🇺🇸](README.md) · **Português**



---

## 📚 Sumário

- [O que é este projeto](#-o-que-é-este-projeto)
- [Como rodar](#-como-rodar)
- [Rotas](#-rotas)
- [Testando](#-testando)
- [O que o código ensina](#-o-que-o-código-ensina)
- [Estrutura do projeto](#-estrutura-do-projeto)

---



## 🎯 O que é este projeto

Uma API REST somente de leitura. Não há banco de dados, camada de persistência
nem classe de serviço — os quatro jogos vivem em uma `List` dentro do próprio
controller. Tudo que normalmente esconderia o comportamento do framework ficou
de fora, justamente para que ele fique visível.

Duas ideias valem ser levadas daqui, e ambas são respondidas em
[O que o código ensina](#-o-que-o-código-ensina):

1. O controller nunca é instanciado com `new`, e mesmo assim existe.
2. Nada no código converte objeto Java em JSON, e mesmo assim sai JSON.

---



## 🚀 Como rodar

Este exercício pertence a `class-content/`, então roda no ambiente
**class-content** — stage `base` do Dockerfile, porta `8082` no host.

**Com Dev Containers** (o caminho normal). Reabra o repositório no container
*Spring Boot - Class Content* e execute:

```bash
cd exercises/challange-01
mvn spring-boot:run
```

**Com Docker Compose puro**, a partir da raiz do repositório:

```bash
docker compose -f docker/docker-compose.yml up -d class-content
docker exec -it learning-spring-boot-class-content bash
cd /app/exercises/challange-01
mvn spring-boot:run
```

> **⚠️ Dois números de porta, uma aplicação só**
>
> A aplicação sempre escuta na **8081**, porque é isso que o
> `application.properties` define — e esse número é válido *dentro* do
> container. O Docker publica essa porta no host como **8082**, um mapeamento
> declarado apenas no `docker/docker-compose.yml`.
>
> Ou seja, o endereço depende de onde parte a requisição: um `curl` rodando
> dentro do container usa `8081`; um navegador ou `curl` na máquina host usa
> `8082`. Os outros ambientes usam portas de host diferentes pelo mesmo motivo —
> é o que permite os três rodarem ao mesmo tempo.

---



## 🔌 Rotas


| #   | Rota             | Devolve                  | Tipo Java                 |
| --- | ---------------- | ------------------------ | ------------------------- |
| 1   | `GET /bem-vindo` | Um texto de apresentação | `String`                  |
| 2   | `GET /destaque`  | Um jogo em destaque      | `Jogo` → objeto JSON      |
| 3   | `GET /jogos`     | O catálogo completo      | `List<Jogo>` → array JSON |


O record `Jogo` tem cinco componentes: `nome`, `categoria`, `dificuldade`,
`possuiMultiplayer` e `tempoConclusao`.

---



## 🧪 Testando

A partir da **máquina host**:

```bash
curl http://localhost:8082/bem-vindo
curl -i http://localhost:8082/destaque
curl -i http://localhost:8082/jogos
```

De **dentro do container**, troque `8082` por `8081`. A flag `-i` imprime os
cabeçalhos da resposta, que é onde aparece o `Content-Type: application/json` —
uma evidência útil para a segunda pergunta abaixo.



`GET /bem-vindo` — um retorno `String`, enviado como corpo da resposta

![Resposta de GET /bem-vindo](docs/screenshot-1.png)

`GET /destaque` — um record, serializado em objeto JSON

![Resposta de GET /destaque](docs/screenshot-2.png)

`GET /jogos` — a lista, serializada em array JSON

![Resposta de GET /jogos](docs/screenshot-3.png)



---



## 💡 O que o código ensina



### Ninguém escreve `new JogoController()`. Então quem cria esse objeto, e quando?

O Spring cria, na inicialização — no exato momento em que o log imprime
`Started JogosApplication in X seconds`.

Durante a subida, o Spring varre as classes do projeto procurando anotações.
Encontra `JogoController` marcada com `@RestController` e cria sozinho uma
instância dela. Daí em diante guarda esse objeto e chama seus métodos para
responder às requisições HTTP.

Entregar ao framework a tarefa de criar objetos, em vez de escrever `new` na
mão, chama-se **Inversão de Controle** (IoC). Um objeto criado assim é um
**bean**.

### Nenhuma linha converte objeto em JSON. Como o Spring sabe fazer isso?

São dois mecanismos distintos que se combinam.

A anotação `@RestController` avisa ao Spring que o retorno de cada método é o
**corpo** da resposta em si, e não o nome de uma página HTML a ser renderizada.

A conversão de fato é feita pelo **Jackson**, biblioteca que já vem dentro do
`spring-boot-starter-web`. Ele age automaticamente sobre cada valor devolvido, e
dá conta de mais do que textos e números — `tempoConclusao` é um
`java.time.Duration`, e chega no JSON como `"PT50H"`, o formato ISO 8601 para
duração. Nada neste projeto pede essa formatação, o que é a prova mais clara de
que a conversão é inteiramente responsabilidade do Jackson.

---



## 📁 Estrutura do projeto

```
challange-01/
├── pom.xml                      # spring-boot-starter-web, devtools, starter-test
├── docs/                        # imagens usadas por este README
└── src/main/
    ├── java/br/edu/faculdade/jogos/
    │   ├── JogosApplication.java   # @SpringBootApplication — o ponto de entrada
    │   ├── JogoController.java     # @RestController — as três rotas
    │   └── Jogo.java               # record — o formato do dado
    └── resources/
        └── application.properties  # nome do app e a porta interna do container
```

`Jogo` é um `record`, não uma classe: cinco componentes, sem getters, sem
construtor, sem `equals`. O Jackson lê records nativamente, então não é preciso
nada além disso para serializar um.