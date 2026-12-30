# Shopping API

API REST responsável pelas compras da aplicação de compras: cadastro e consulta de compras e seus itens.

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

## Endpoints

| Método | Caminho | Descrição | Status |
|---|---|---|---|
| `GET` | `/shopping` | Lista todas as compras | 200 |
| `GET` | `/shopping/{id}` | Busca uma compra pelo id | 200, 400, 404 |
| `GET` | `/shopping/user/{userIdentifier}` | Compras de um usuário | 200 |
| `GET` | `/shopping/date?date=AAAA-MM-DD` | Compras feitas em um dia | 200, 400 |
| `GET` | `/shopping/product/{productIdentifier}` | Compras que contêm um produto | 200 |
| `GET` | `/shopping/search?dataInicio=&dataFim=&valorMinimo=` | Busca por período e valor mínimo (filtros opcionais) | 200, 400 |
| `GET` | `/shopping/report?dataInicio=&dataFim=` | Quantidade, soma e média das compras do período | 200, 400 |
| `POST` | `/shopping` | Cadastra uma compra | 201, 400 |

Exemplo de cadastro:

```json
{
  "userIdentifier": "user-1",
  "items": [
    { "productIdentifier": "TV-001", "price": 2499.90 }
  ]
}
```

Os campos `id`, `date` e `total` são somente leitura: o servidor gera o id, grava a data atual e calcula o total somando os preços dos itens.

A integração com a `user-api` e a `product-api` ainda não foi feita: usuário, produto e preço são aceitos como enviados.

## Documentação da API

- Swagger UI: <http://localhost:8082/swagger-ui.html>
- Especificação OpenAPI: <http://localhost:8082/v3/api-docs>

## Coleção do Postman

O arquivo [`postman/shopping-api.postman_collection.json`](postman/shopping-api.postman_collection.json) contém todos os endpoints atuais da API.

1. Suba a aplicação.
2. No Postman, clique em **Import** e selecione o arquivo.
3. Execute primeiro **Cadastrar compra**: ela preenche as variáveis `compraId` e `data` usadas nas consultas.

A URL padrão (`http://localhost:8082`) pode ser alterada na variável `baseUrl` da coleção.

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
