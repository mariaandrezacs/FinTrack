# FinTrack

Sistema de gestão financeira pessoal — backend em Java/Spring Boot com interface web server-side (Thymeleaf) e API REST.

O FinTrack permite gerenciar contas financeiras, registrar receitas e despesas, organizar movimentações por categorias, acompanhar saldos, criar orçamentos mensais, estabelecer metas financeiras e consultar relatórios e indicadores.

## Stack

- **Java 21 LTS**
- **Spring Boot 3.4.1** (Web, Data JPA, Validation, Thymeleaf)
- **Hibernate 6** (via Spring Data JPA)
- **PostgreSQL 16** (Docker: `postgres:16-alpine`)
- **Maven**
- **Flyway** (migrações, `flyway-core` + `flyway-database-postgresql`)
- **springdoc-openapi 2.8.6** (Swagger UI)
- **JUnit 5 + Mockito** (via `spring-boot-starter-test`)
- **Docker / Docker Compose**

## Como rodar

```bash
# 1. Subir o PostgreSQL
docker compose up -d

# 2. Rodar a aplicação
# Maven está em tools/apache-maven-3.9.9 (gitignored). Alternativa: instalar Maven no sistema.
tools/apache-maven-3.9.9/bin/mvn spring-boot:run
```

- API REST: `http://localhost:8080`
- Interface web: `http://localhost:8080` (dashboard, transações, contas, categorias, orçamentos, metas e usuários)
- Swagger UI: `http://localhost:8080/swagger-ui.html`

> **Autenticação:** ainda não implementada. O sistema usa automaticamente o primeiro usuário cadastrado. Cadastre um usuário em `/users` na primeira execução.


## Arquitetura

Arquitetura em camadas, organizada por domínio:

```
src/main/java/com/fintrack
├── FinTrackApplication.java
├── config/
├── common/
│   ├── exception/
│   └── response/
├── user/
├── account/
├── category/
├── transaction/
├── budget/
├── goal/
└── web/                  # PageController — páginas Thymeleaf
```

As páginas ficam em `src/main/resources/templates/` e usam um layout compartilhado (`layout.html`) com Bootstrap 5 via CDN.

Cada domínio segue a separação:

- **Controller** — recebe requisições HTTP e retorna respostas
- **Service** — concentra as regras de negócio
- **Repository** — operações de persistência
- **Entity** — modelo persistido
- **DTO** — dados de entrada/saída da API

## Modelo de dados (previsto)

| Entidade | Campos principais |
|---|---|
| `User` | id, name, email, password, createdAt |
| `Account` | id, name, type, initialBalance, currentBalance, user, createdAt |
| `Category` | id, name, type (INCOME/EXPENSE), user |
| `Transaction` | id, description, amount, type, date, account, category, createdAt |
| `Budget` | id, category, monthlyLimit, referenceMonth, user |
| `Goal` | id, name, targetAmount, currentAmount, deadline, user |

> Valores monetários usam `BigDecimal` — nunca `float`/`double`.

## Status do projeto

✅ MVP implementado: CRUD completo de `User`, `Account`, `Category`, `Transaction`, `Budget` e `Goal`, com atualização automática de saldo, validações de negócio e tratamento padronizado de erros. Testes unitários em `TransactionService` e `GoalService`.

✅ Interface web com Thymeleaf: dashboard com resumo do mês, registro e filtro de transações, gerenciamento de contas, categorias, orçamentos e metas (com contribuições e barra de progresso).

🔜 Próximos passos: autenticação (Spring Security + BCrypt), edição de registros pela interface e relatórios/gráficos.