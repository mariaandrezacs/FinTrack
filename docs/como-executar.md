# Como executar

## Pré-requisitos

- **Java 21** (`java -version`)
- **Docker + Docker Compose**
- **Maven** — o projeto usa o Maven local em `tools/apache-maven-3.9.9` (gitignored). Se preferir, instale o Maven no sistema e use `mvn` diretamente.

## Setup

```bash
# 1. Subir o PostgreSQL (porta 5434 no host)
docker compose up -d

# 2. Rodar a aplicação
tools/apache-maven-3.9.9/bin/mvn spring-boot:run
```

No primeiro start, o Flyway cria todo o schema automaticamente (`V1__init.sql`).

## Acessos

| Recurso | URL |
|---|---|
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| PostgreSQL | `localhost:5434` — db/user/password: `fintrack` |

## Comandos úteis

```bash
# Compilar
tools/apache-maven-3.9.9/bin/mvn compile

# Rodar testes
tools/apache-maven-3.9.9/bin/mvn test

# Build do jar
tools/apache-maven-3.9.9/bin/mvn package

# Parar o PostgreSQL
docker compose down

# Parar a aplicação (se rodando em background)
pkill -f FinTrackApplication
```

## Problemas comuns

| Sintoma | Causa provável | Solução |
|---|---|---|
| `Port 5432/5433 already allocated` | Outra instância de Postgres na máquina | O compose já usa **5434**; se mudar, ajuste `spring.datasource.url` em `application.yml` |
| `Connection refused` no startup | Postgres não está no ar | `docker compose up -d` e aguarde o healthcheck |
| Erro de validação do Hibernate no start | Entity divergente do schema | Crie uma nova migration Flyway — nunca edite migrations já aplicadas |
| `flyway_schema_history` corrompido | Migration editada após aplicada | Em dev, `docker compose down -v` recria o volume do zero |

## Estrutura de testes

```
src/test/java/com/fintrack
├── transaction/service/TransactionServiceTest.java   # saldo, tipos, update/delete
└── goal/service/GoalServiceTest.java                 # contribuições, limites
```

Testes unitários com **JUnit 5 + Mockito** — services testados isoladamente, sem banco.
