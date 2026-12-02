# API — Referência de endpoints

Base URL: `http://localhost:8080` · Documentação interativa: `/swagger-ui.html`

Formato de erro padronizado (`ApiError`):

```json
{
  "timestamp": "2026-12-02T13:06:08Z",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "O tipo da transação (INCOME) não corresponde ao tipo da categoria (EXPENSE)",
  "path": "/api/transactions",
  "fieldErrors": []
}
```

Erros de validação (`400`) preenchem `fieldErrors` com `field` + `message` por campo.

---

## Users — `/api/users`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/users` | Criar usuário (201) |
| GET | `/api/users` | Listar usuários |
| GET | `/api/users/{id}` | Buscar por ID |
| PUT | `/api/users/{id}` | Atualizar |
| DELETE | `/api/users/{id}` | Excluir (204) |

**UserRequest**: `name`*, `email`*, `password`* (min 6)
**UserResponse**: `id`, `name`, `email`, `createdAt` — senha nunca é retornada.

---

## Accounts — `/api/accounts`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/accounts` | Criar conta (201) |
| GET | `/api/accounts` | Listar — filtro opcional `?userId=` |
| GET | `/api/accounts/{id}` | Buscar por ID |
| PUT | `/api/accounts/{id}` | Atualizar |
| DELETE | `/api/accounts/{id}` | Excluir (204) |

**AccountRequest**: `name`*, `type`* (`CHECKING`/`SAVINGS`/`CREDIT`/`CASH`), `initialBalance`* (≥ 0), `userId`*
**AccountResponse**: inclui `currentBalance` — atualizado pelas transações.

---

## Categories — `/api/categories`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/categories` | Criar categoria (201) |
| GET | `/api/categories` | Listar — filtros `?userId=` e `?type=` |
| GET | `/api/categories/{id}` | Buscar por ID |
| PUT | `/api/categories/{id}` | Atualizar |
| DELETE | `/api/categories/{id}` | Excluir (204) |

**CategoryRequest**: `name`*, `type`* (`INCOME`/`EXPENSE`), `userId`*
Nome único por usuário — duplicado retorna 422.

---

## Transactions — `/api/transactions`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/transactions` | Criar transação (201) — atualiza saldo da conta |
| GET | `/api/transactions` | Buscar com filtros: `accountId`, `categoryId`, `type`, `startDate`, `endDate` (ISO `yyyy-MM-dd`) |
| GET | `/api/transactions/{id}` | Buscar por ID |
| PUT | `/api/transactions/{id}` | Atualizar — reverte saldo antigo e aplica o novo |
| DELETE | `/api/transactions/{id}` | Excluir (204) — reverte efeito no saldo |

**TransactionRequest**: `description`*, `amount`* (> 0), `type`*, `date`* (`yyyy-MM-dd`), `accountId`*, `categoryId`*

Regras:
- `type` deve ser igual ao `type` da categoria → senão **422**.
- `INCOME` soma ao saldo; `EXPENSE` subtrai.

---

## Budgets — `/api/budgets`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/budgets` | Criar orçamento (201) |
| GET | `/api/budgets` | Listar — filtros `?userId=` e `?referenceMonth=` |
| GET | `/api/budgets/{id}` | Buscar por ID |
| PUT | `/api/budgets/{id}` | Atualizar |
| DELETE | `/api/budgets/{id}` | Excluir (204) |

**BudgetRequest**: `monthlyLimit`* (≥ 0), `referenceMonth`* (normalizado para dia 1), `categoryId`*, `userId`*

Regras:
- Categoria deve ser do tipo `EXPENSE` → senão **422**.
- Um orçamento por categoria+mês → duplicado retorna **422**.

---

## Goals — `/api/goals`

| Método | Path | Descrição |
|---|---|---|
| POST | `/api/goals` | Criar meta (201) |
| GET | `/api/goals` | Listar — filtro `?userId=` |
| GET | `/api/goals/{id}` | Buscar por ID |
| PUT | `/api/goals/{id}` | Atualizar |
| PATCH | `/api/goals/{id}/contributions` | Adicionar contribuição — body `{"amount": 1000.00}` |
| DELETE | `/api/goals/{id}` | Excluir (204) |

**GoalRequest**: `name`*, `targetAmount`* (> 0), `deadline` (opcional), `userId`*

Regra: contribuição que excede `targetAmount` retorna **422**.

---

## Códigos de status

| Código | Quando |
|---|---|
| 200 | Sucesso em leitura/atualização |
| 201 | Recurso criado |
| 204 | Exclusão bem-sucedida |
| 400 | Erro de validação Bean Validation |
| 404 | Recurso não encontrado |
| 422 | Regra de negócio violada |
| 500 | Erro interno |
