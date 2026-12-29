# Shopping API

API REST responsável pelas compras da aplicação de compras. Por enquanto contém somente a estrutura do projeto, sem endpoints.

## Tecnologias

- Java 21
- Spring Boot 4.2.0 (Web MVC, Data JPA, Validation)
- PostgreSQL com migrations em Flyway
- springdoc-openapi (Swagger UI)
- Lombok
- Maven (wrapper incluído)

## Como executar

### Pré-requisitos

- JDK 21
- PostgreSQL em execução

### Banco de dados

Crie o banco (o schema `shopping` é criado pelo Flyway):

```sql
CREATE DATABASE dev;
```

A conexão pode ser alterada por variáveis de ambiente:

| Variável | Padrão |
|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/dev` |
| `DB_USER` | `postgres` |
| `DB_PASSWORD` | `postgres` |

### Subir a aplicação

```bash
./mvnw spring-boot:run
```

No Windows PowerShell, use `.\mvnw.cmd` no lugar de `./mvnw`.

A API fica disponível em `http://localhost:8082`.

## Documentação da API

- Swagger UI: <http://localhost:8082/swagger-ui.html>
- Especificação OpenAPI: <http://localhost:8082/v3/api-docs>

## Testes

```bash
./mvnw test
```

O teste de inicialização da aplicação precisa do PostgreSQL em execução.

## Estrutura

```
src/main/java/com/victorgabdev/shopping_api
├── config       # Configuração do OpenAPI
├── controller   # Endpoints REST
├── dto          # Objetos de entrada e saída
├── exception    # Exceções e tratamento de erros
├── model        # Entidades JPA
├── repository   # Acesso a dados
└── service      # Regras de negócio
src/main/resources/db/migration   # Migrations do Flyway
```
