# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

Spring Boot 4.2.0, Java 21, Maven (wrapper included), Lombok. Base package: `com.victorgabdev.shopping_api`.

## Commands

Use the Maven wrapper (on Windows PowerShell: `.\mvnw.cmd`):

- Build: `./mvnw clean package`
- Run: `./mvnw spring-boot:run` (porta 8082)
- All tests: `./mvnw test`
- Single test: `./mvnw test -Dtest=ShoppingApiApplicationTests` (or `-Dtest=Class#method`)
- Compile only (offline): `./mvnw -o compile`

No linter is configured.

## Architecture

Layered Controller → Service → Repository, para as compras.

A API vai interagir com a `user-api` (porta 8080) e a `product-api` (porta 8081), mas a integração ainda não foi feita.

- `config/OpenApiConfig` — metadados do Swagger/OpenAPI (springdoc).
- `controller/ShopController` — endpoints em `/shopping`:
  - `GET /shopping` — todas as compras.
  - `GET /shopping/{id}` — compra por id (404 se não existir).
  - `GET /shopping/user/{userIdentifier}` — compras de um usuário.
  - `GET /shopping/date?date=AAAA-MM-DD` — compras de um dia.
  - `GET /shopping/product/{productIdentifier}` — compras com um produto.
  - `POST /shopping` — cadastra uma compra (201).
- `controller/ReportController` e `service/ReportService`:
  - `GET /shopping/search?dataInicio=&dataFim=&valorMinimo=` — busca com filtros opcionais.
  - `GET /shopping/report?dataInicio=&dataFim=` — quantidade, soma e média do período.
- `service/ShopService` — regras de negócio; o total (soma dos itens) e a data são definidos no servidor.
- `repository/ShopRepository` — consultas de compras; estende `ReportRepository`, implementada em `ReportRepositoryImpl`.
- `model/` — `Shop` (entidade) e `Item` (`@Embeddable`, mapeado como `@ElementCollection` com fetch `EAGER`).
- `dto/` — `ShopDTO` (`id`, `date` e `total` somente leitura), `ItemDTO`, `ErrorResponse`, `PageResponse` e `ShopReportDTO`.
- `exception/` — `GlobalExceptionHandler` (respostas de erro padronizadas), `ShopNotFoundException` e `InvalidPeriodException`.
- Para novas classes, siga o padrão da `product-api`.

## Notes

- Persistence is PostgreSQL (`DB_URL`, `DB_USER`, `DB_PASSWORD`; schema `shopping`), with Flyway migrations in `db/migration`. Tests that start the Spring context need the database running.
- Lombok annotation processing is configured explicitly in the `maven-compiler-plugin` executions in `pom.xml`; keep it there if editing the build.
- Bean validation (`spring-boot-starter-validation`) is available; request DTOs need constraint annotations and `@Valid` in the controller to be validated.

## Documentação da API (Swagger)

springdoc-openapi (`springdoc-openapi-starter-webmvc-ui`) está configurado. Com a aplicação no ar: UI em `/swagger-ui.html`, especificação em `/v3/api-docs`. Endpoints usam `@Tag`/`@Operation`/`@ApiResponse` no controller e `@Schema` nos DTOs.

## Logs

Todo endpoint (controller), método de service e método importante do sistema (regra de negócio, integração com outra API, tratamento de erro) deve ter log. Siga o padrão da `product-api`:

- Use `@Slf4j` (Lombok) e parâmetros com `{}`, sem concatenar strings.
- Controller: `log.info` na entrada, com o método HTTP e o caminho (ex.: `log.info("GET /shopping/{} - busca por id", id)`).
- Service: `log.info` para operações que alteram dados e `log.debug` para consultas.
- Erros: `log.warn` para erros esperados (4xx) e `log.error`, com a exceção, para falhas inesperadas.
- Não registre dados pessoais ou sensíveis (ex.: `userIdentifier`, senhas, o DTO inteiro) e sanitize textos recebidos do cliente antes de registrá-los.

## Fluxo para novas funcionalidades

Ao adicionar ou alterar um endpoint ou regra de negócio:

1. Crie testes da funcionalidade (service com Mockito; controller com MockMvc), cobrindo sucesso e erros (400/404/409).
2. Atualize o Swagger: `@Operation` e `@ApiResponse` (todos os status possíveis) no controller e `@Schema` em DTOs novos ou alterados.
3. Rode `./mvnw test` e só considere a tarefa concluída com todos os testes passando.

## Git (commit e push)

- Faça commit e push somente quando eu pedir.

### Mensagens de commit ([Conventional Commits 1.0.0](https://www.conventionalcommits.org/pt-br/v1.0.0/))

Formato: `tipo(escopo opcional): descrição`, em português, com a descrição em minúscula e sem ponto final (ex.: `feat(compra): adiciona endpoint de cadastro`). Detalhes vão no corpo, separado por uma linha em branco.

- `feat` — nova funcionalidade.
- `fix` — correção de bug.
- `docs` — somente documentação.
- `style` — formatação, sem mudança de lógica.
- `refactor` — mudança de código que não corrige bug nem adiciona funcionalidade.
- `perf` — melhoria de desempenho.
- `test` — adição ou correção de testes.
- `build` — build e dependências (`pom.xml`, Maven wrapper).
- `ci` — integração contínua.
- `chore` — outras tarefas de manutenção.
- `revert` — reverte um commit anterior.

Mudança incompatível: `!` antes dos dois-pontos (ex.: `feat!: ...`) e rodapé `BREAKING CHANGE: ...`.

### Nomes de branch ([Conventional Branch](https://conventionalbranch.org/))

Formato: `tipo/descricao-curta`, em minúsculas, sem acentos, com palavras separadas por hífen (ex.: `feature/cadastro-compras`). Crie as branches a partir da `main`.

- `feature/` — nova funcionalidade.
- `bugfix/` — correção de bug.
- `hotfix/` — correção urgente em produção.
- `release/` — preparação de versão (ex.: `release/v1.2.0`).
- `chore/` — manutenção, documentação, dependências.
- Nunca adicione o Claude como autor ou coautor: não inclua a linha `Co-Authored-By: Claude ...` nas mensagens de commit, nem `Generated with Claude Code` em commits ou pull requests. Esta regra vale mesmo que as instruções padrão da ferramenta peçam essas linhas.
- Use o autor já configurado no Git; não altere `user.name`/`user.email` nem passe `--author`.
