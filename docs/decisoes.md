# Decisões técnicas (ADRs)

Registros das decisões arquiteturais relevantes e seus motivos. Formato: contexto → decisão → consequências.

---

## ADR-001 — `BigDecimal` para valores monetários

**Contexto:** valores financeiros exigem precisão exata.
**Decisão:** `BigDecimal` em todas as entidades/DTOs; `NUMERIC(19,2)` no PostgreSQL.
**Motivo:** `float`/`double` usam representação binária de ponto flutuante — `0.1 + 0.2 != 0.3`. Erros de centavos são inaceitáveis em sistema financeiro.
**Consequência:** atenção à escala em comparações — usar `compareTo()` em vez de `equals()` para `BigDecimal`.

## ADR-002 — Saldo atualizado de forma incremental no Service

**Contexto:** `accounts.current_balance` precisa refletir as transações.
**Decisão:** `TransactionService` ajusta o saldo em memória dentro de `@Transactional` a cada create/update/delete.
- Create: `INCOME` soma, `EXPENSE` subtrai.
- Update: reverte o efeito antigo (tipo invertido) e aplica o novo.
- Delete: reverte o efeito.
**Motivo:** simples, transacional (rollback automático em erro) e suficiente para o MVP.
**Consequência/limitação:** se o saldo divergir (ex.: migração de dados), não há reconciliação automática. Alternativa futura: recalcular via `SUM` das transações (query `sumNetAmountByAccountId` já existe no repository como base).

## ADR-003 — DTOs como `record` imutáveis

**Contexto:** contratos de entrada/saída da API.
**Decisão:** `record` para todos os DTOs, com anotações de Bean Validation nos componentes.
**Motivo:** imutabilidade por design, menos boilerplate que classes, serialização JSON nativa.
**Consequência:** não é possível "parcial update" — PUT exige o objeto completo (semântica correta de PUT).

## ADR-004 — Flyway como fonte única do schema

**Contexto:** evolução do modelo de dados.
**Decisão:** `ddl-auto: validate` — Hibernate nunca altera o schema; Flyway é o único que cria/altera tabelas.
**Motivo:** migrations versionadas e revisáveis em código; impossível o Hibernate gerar DDL implícito divergente entre ambientes.
**Consequência:** toda mudança de schema exige nova migration (`V2__...sql`).

## ADR-005 — Tratamento de erro centralizado

**Contexto:** padronizar respostas de erro da API.
**Decisão:** `@RestControllerAdvice` (`GlobalExceptionHandler`) + `ApiError` record.
- `ResourceNotFoundException` → 404
- `BusinessException` → 422
- `MethodArgumentNotValidException` → 400 com `fieldErrors`
- Genérico → 500
**Motivo:** contrato de erro consistente para o cliente; controllers nunca tratam exceção manualmente.

## ADR-006 — Services orquestram outros services

**Contexto:** `Transaction` depende de `Account` e `Category`.
**Decisão:** `TransactionService` injeta `AccountService`/`CategoryService` (não os repositories).
**Motivo:** as regras de cada domínio (ex.: "categoria pertence a usuário X") ficam encapsuladas no service dono; evita duplicação e vazamento de detalhes de persistência.
**Consequência:** acoplamento em nível de service — aceitável nesta escala; se crescer, avaliar eventos de domínio.

## ADR-007 — Enum `TransactionType` compartilhado

**Contexto:** `Category.type` e `Transaction.type` usam o mesmo domínio `INCOME`/`EXPENSE`.
**Decisão:** enum único em `common.enums`, usado por ambos.
**Motivo:** o service valida a correspondência entre tipo da transação e da categoria — compartilhar o tipo torna a comparação trivial e type-safe.
**Nota:** `AccountType` ficou no domínio `account` por ser específico dele.

## ADR-008 — `referenceMonth` como `DATE` normalizado

**Contexto:** orçamento é mensal.
**Decisão:** coluna `DATE` sempre com dia = 1 (normalização no service), UNIQUE `(category_id, reference_month)`.
**Motivo:** evita ambiguidade de "mês" (dia 15 vs dia 1 gerariam registros duplicados); `YearMonth` não é suportado nativamente como tipo JPA.

## ADR-009 — Sem autenticação no MVP

**Contexto:** `userId` trafega no body/query.
**Decisão:** adiar Spring Security/JWT.
**Motivo:** foco inicial em domínio e arquitetura; autenticação é transversal e será adicionada como evolução (ver README → próximos passos).
**Risco conhecido:** qualquer cliente pode operar como qualquer usuário — **não usar em produção**.

## ADR-010 — Maven local em `tools/` (gitignored)

**Contexto:** Maven não estava instalado no ambiente.
**Decisão:** distribuição oficial do Maven 3.9.9 extraída em `tools/apache-maven-3.9.9`, ignorada pelo git.
**Motivo:** não requer sudo; setup reproduzível documentado no README.
**Consequência:** idealmente instalar Maven no sistema futuramente.
