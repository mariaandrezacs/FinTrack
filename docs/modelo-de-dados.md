# Modelo de dados

Schema gerenciado por Flyway — migration inicial: `src/main/resources/db/migration/V1__init.sql`.

## Diagrama de relacionamentos

```
users ──┬──< accounts ──< transactions >── categories ──< budgets
        │                                                    │
        ├──< categories                                     │
        │                                                    │
        └──< goals                                          │
        └──< budgets (user_id direto)                       │
```

## Tabelas

### `users`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| name | VARCHAR(120) | NOT NULL |
| email | VARCHAR(180) | NOT NULL, UNIQUE |
| password | VARCHAR(255) | NOT NULL |
| created_at | TIMESTAMP | DEFAULT now() |

### `accounts`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| name | VARCHAR(120) | NOT NULL |
| type | VARCHAR(30) | NOT NULL — `CHECKING`, `SAVINGS`, `CREDIT`, `CASH` |
| initial_balance | NUMERIC(19,2) | NOT NULL |
| current_balance | NUMERIC(19,2) | NOT NULL — inicializado com `initial_balance` |
| user_id | BIGINT | FK → users |
| created_at | TIMESTAMP | DEFAULT now() |

### `categories`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| name | VARCHAR(120) | NOT NULL |
| type | VARCHAR(10) | NOT NULL, CHECK `IN ('INCOME','EXPENSE')` |
| user_id | BIGINT | FK → users |
| — | — | UNIQUE `(user_id, name)` |

### `transactions`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| description | VARCHAR(255) | NOT NULL |
| amount | NUMERIC(19,2) | NOT NULL, CHECK `> 0` |
| type | VARCHAR(10) | NOT NULL, CHECK `IN ('INCOME','EXPENSE')` |
| transaction_date | DATE | NOT NULL |
| account_id | BIGINT | FK → accounts |
| category_id | BIGINT | FK → categories |
| created_at | TIMESTAMP | DEFAULT now() |

Índices em `account_id`, `category_id` e `transaction_date` (filtros comuns de consulta).

### `budgets`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| monthly_limit | NUMERIC(19,2) | NOT NULL, CHECK `>= 0` |
| reference_month | DATE | NOT NULL — sempre normalizado para o dia 1 |
| category_id | BIGINT | FK → categories |
| user_id | BIGINT | FK → users |
| — | — | UNIQUE `(category_id, reference_month)` |

### `goals`
| Coluna | Tipo | Regras |
|---|---|---|
| id | BIGSERIAL | PK |
| name | VARCHAR(120) | NOT NULL |
| target_amount | NUMERIC(19,2) | NOT NULL, CHECK `> 0` |
| current_amount | NUMERIC(19,2) | NOT NULL DEFAULT 0, CHECK `>= 0` |
| deadline | DATE | opcional |
| user_id | BIGINT | FK → users |
| created_at | TIMESTAMP | DEFAULT now() |

## Regras de negócio no modelo

- **`current_balance`** de `accounts` é derivado: `initial_balance` + soma das transações. É mantido de forma incremental pelo `TransactionService`.
- **`type` de `transactions` deve igualar `type` da `category`** — validado no service (retorna 422).
- **`reference_month`** é sempre o primeiro dia do mês (normalizado no service), permitindo a constraint UNIQUE por categoria+mês.
- **Orçamento só para categorias `EXPENSE`** — validado no `BudgetService`.
- **Contribuição em meta não pode exceder `target_amount`** — validado no `GoalService`.

## Convenções

- Valores monetários: `NUMERIC(19,2)` no banco, `BigDecimal` no Java.
- Datas "de evento" (`transaction_date`, `deadline`, `reference_month`): `DATE` / `LocalDate`.
- Instantes técnicos (`created_at`): `TIMESTAMP` / `Instant`.
- Enums persistidos como `VARCHAR` via `@Enumerated(EnumType.STRING)` — legível no banco e seguro contra reordenação de ordinal.
