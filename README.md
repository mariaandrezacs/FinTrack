# FinTrack

Sistema de gestão financeira pessoal — backend em Java/Spring Boot.

O FinTrack permite gerenciar contas financeiras, registrar receitas e despesas, organizar movimentações por categorias, acompanhar saldos, criar orçamentos mensais, estabelecer metas financeiras e consultar relatórios e indicadores.

## Stack

- **Java 21 LTS**
- **Spring Boot** (Web, Data JPA)
- **Hibernate**
- **PostgreSQL**
- **Maven**
- **Flyway** (migrações)
- **Bean Validation**
- **JUnit 5 + Mockito** (testes)
- **Docker / Docker Compose**
- **Swagger / OpenAPI**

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
└── goal/
```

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

🚧 Em fase de planejamento. A implementação ainda não foi iniciada — consulte `planejamento.md` para o detalhamento completo dos requisitos.