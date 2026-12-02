# Arquitetura

## Visão geral

O FinTrack adota **arquitetura em camadas** combinada com **organização por domínio** (package-by-feature). Cada domínio é autocontido e segue a mesma estrutura interna.

```
HTTP Request
    │
    ▼
┌─────────────┐     validação Bean Validation (@Valid)
│  Controller │ ──────────────────────────────────────┐
└─────────────┘                                       │
    │ DTO (record)                                    │
    ▼                                                 ▼
┌─────────────┐     regras de negócio          ┌──────────────┐
│   Service   │ ─────────────────────────────► │  Repository  │
└─────────────┘                                └──────────────┘
    │                                             │
    ▼                                             ▼
  DTO Response                              Entity (JPA)
```

## Camadas e responsabilidades

| Camada | Pacote | Responsabilidade | O que NÃO faz |
|---|---|---|---|
| Controller | `*/controller` | Receber HTTP, validar entrada (`@Valid`), delegar ao service, definir status HTTP | Regras de negócio, acesso a banco |
| Service | `*/service` | Regras de negócio, orquestração entre domínios, transações (`@Transactional`) | SQL, detalhes de persistência |
| Repository | `*/repository` | Persistência via Spring Data JPA | Regras de negócio |
| Entity | `*/entity` | Modelo persistido (mapeamento JPA) | Lógica de negócio complexa |
| DTO | `*/dto` | Contrato de entrada/saída da API | Persistência |

## Estrutura de pacotes

```
com.fintrack
├── FinTrackApplication.java
├── config/                  # Configurações transversais (OpenAPI)
├── common/
│   ├── enums/               # TransactionType (INCOME/EXPENSE) — compartilhado
│   ├── exception/           # Exceções de domínio + GlobalExceptionHandler
│   └── response/            # ApiError — formato padronizado de erro
├── user/                    # cada domínio contém:
│   ├── controller/          #   controller/
│   ├── service/             #   service/
│   ├── repository/          #   repository/
│   ├── entity/              #   entity/
│   └── dto/                 #   dto/
├── account/                 #   (+ enums/ quando necessário, ex.: AccountType)
├── category/
├── transaction/
├── budget/
└── goal/
```

## Fluxo de uma requisição (ex.: criar transação)

1. `TransactionController.create()` recebe o `TransactionRequest` (record com validações).
2. Bean Validation rejeita dados inválidos → `400` com `fieldErrors`.
3. `TransactionService.create()`:
   - Carrega `Account` e `Category` via services dos respectivos domínios.
   - Valida que `type` da transação == `type` da categoria → senão `422`.
   - Persiste a transação.
   - Atualiza `currentBalance` da conta (`+` para INCOME, `-` para EXPENSE).
4. `GlobalExceptionHandler` converte exceções em `ApiError` padronizado.

## Decisões de design

- **Services chamam outros services** (ex.: `TransactionService` usa `AccountService` e `CategoryService`) em vez de repositórios diretamente — mantém as regras de cada domínio encapsuladas.
- **`findEntity()` público nos services** — método de conveniência para outros domínios obterem a entidade ou receberem `ResourceNotFoundException` padronizado.
- **`open-in-view: false`** — evita o anti-padrão de lazy loading fora da transação; os services executam dentro de `@Transactional`.
- **`ddl-auto: validate`** — o schema é propriedade do Flyway; o Hibernate apenas verifica consistência no startup.
