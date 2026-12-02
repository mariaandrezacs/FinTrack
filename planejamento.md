# Projeto FinTrack — Sistema de Gestão Financeira Pessoal

## 1. Contexto e objetivo

Quero desenvolver um sistema de gestão financeira pessoal chamado **FinTrack**, utilizando Java e Spring Boot.

Este projeto possui dois objetivos principais:

1. Construir uma aplicação backend funcional, organizada, escalável e preparada para evolução.
2. Utilizar o desenvolvimento como uma jornada de aprendizado prático de Java, orientação a objetos, Spring Boot, persistência de dados e arquitetura de software.

Você deverá atuar simultaneamente como:

- Arquiteto de software.
- Desenvolvedor Java sênior.
- Especialista em Spring Boot.
- Mentor técnico responsável pelo meu aprendizado.

**Importante:** não quero apenas que você escreva código. Quero compreender as decisões técnicas, os conceitos utilizados e os motivos pelos quais cada implementação foi escolhida.

## 2. Descrição do sistema

O FinTrack será uma aplicação de gestão financeira pessoal que permitirá aos usuários:

- Gerenciar suas contas financeiras.
- Registrar receitas e despesas.
- Organizar movimentações por categorias.
- Acompanhar saldos.
- Criar orçamentos mensais.
- Estabelecer metas financeiras.
- Consultar relatórios e indicadores.

## 3. Stack tecnológica

Utilize as seguintes tecnologias:

- Java 21 LTS.
- Spring Boot, utilizando uma versão estável e compatível.
- Spring Web.
- Spring Data JPA.
- Hibernate.
- PostgreSQL.
- Maven.
- Flyway.
- Bean Validation.
- JUnit 5.
- Mockito.
- Docker e Docker Compose.
- Swagger / OpenAPI.

Utilize boas práticas de desenvolvimento e dependências compatíveis entre si.

## 4. Arquitetura e organização

Adote inicialmente uma arquitetura em camadas, com separação clara de responsabilidades.

Organize o projeto em módulos ou pacotes por domínio, evitando concentrar toda a aplicação em uma única estrutura genérica.

Estrutura de referência:

src/main/java/com/fintrack
├── FinTrackApplication.java
├── config/
├── common/
│   ├── exception/
│   └── response/
├── user/
│   ├── controller/
│   ├── service/
│   ├── repository/
│   ├── entity/
│   └── dto/
├── account/
├── category/
├── transaction/
├── budget/
└── goal/

Adapte essa estrutura conforme a evolução do projeto, mantendo consistência.

Responsabilidades:

- Controller: receber requisições HTTP e retornar respostas.
- Service: concentrar as regras de negócio.
- Repository: realizar operações de persistência.
- Entity: representar o modelo persistido.
- DTO: controlar os dados de entrada e saída da API.
- Config: centralizar configurações.
- Exception: padronizar o tratamento de erros.

Não coloque regras de negócio nos Controllers nem lógica de persistência nos Services.

## 5. Modelagem inicial

Comece identificando as entidades e seus relacionamentos.

Entidades previstas:

### User
- id
- name
- email
- password
- createdAt

### Account
- id
- name
- type
- initialBalance
- currentBalance
- user
- createdAt

### Category
- id
- name
- type (INCOME ou EXPENSE)
- user

### Transaction
- id
- description
- amount
- type (INCOME ou EXPENSE)
- date
- account
- category
- createdAt

### Budget
- id
- category
- monthlyLimit
- referenceMonth
- user

### Goal
- id
- name
- targetAmount
- currentAmount
- deadline
- user

Utilize BigDecimal para valores monetários. Não utilize float ou double para representar valores financeiros.