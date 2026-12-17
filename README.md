# product-api

API REST somente leitura para consulta de produtos e saldo de estoque de um banco **Firebird** legado (sistema de caixa).

| | |
|---|---|
| Linguagem | Java 17+ |
| Framework | Spring Boot 4.2 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation) |
| ORM | Hibernate 7 + `FirebirdDialect` (hibernate-community-dialects) |
| Banco | Firebird (driver Jaybird 5) |
| Testes | JUnit 5, Mockito, MockMvc, H2, Spring Cloud Contract |

---

## Sumário

- [Arquitetura](#arquitetura)
- [Fluxo de uma requisição](#fluxo-de-uma-requisição)
- [Endpoints](#endpoints)
- [Autenticação e CORS](#autenticação-e-cors)
- [Erros](#erros)
- [Banco de dados](#banco-de-dados)
- [Configuração](#configuração)
- [Como executar](#como-executar)
- [Testes](#testes)

---

## Arquitetura

O projeto segue **Clean Architecture / Ports & Adapters**: o domínio e a aplicação não conhecem JPA nem HTTP; a infraestrutura implementa as portas do domínio.

```mermaid
flowchart LR
    Client([Cliente HTTP])

    subgraph presentation
        SEC[SecurityConfig<br/>ApiKeyAuthenticationFilter]
        CTRL[ProductController]
        EH[GlobalExceptionHandler]
    end

    subgraph application
        SVC[ProductService]
        MAP[ProductMapper]
        DTO[ProductResponseDTO]
    end

    subgraph domain
        PROD[Product]
        PR[[ProductRepository<br/>porta]]
        ER[[EstoqueRepository<br/>porta]]
    end

    subgraph infrastructure.persistence
        PRA[ProductRepositoryAdapter]
        ERA[EstoqueRepositoryAdapter]
        JPR[JpaProductRepository]
        JER[JpaEstoqueRepository]
    end

    DB[(Firebird<br/>PRODUTO / ESTOQUE)]

    Client --> SEC --> CTRL --> SVC
    SVC --> PR & ER
    SVC --> MAP --> DTO
    PRA -. implementa .-> PR
    ERA -. implementa .-> ER
    PRA --> JPR --> DB
    ERA --> JER --> DB
```

### Camadas e pacotes

```
src/main/java/com/example/product
├── ProductApiApplication.java
├── domain                          # Regras e contratos; sem dependência de JPA/HTTP
│   ├── entity/Product              # record imutável do produto
│   └── port/                       # interfaces implementadas pela infraestrutura
│       ├── ProductRepository
│       └── EstoqueRepository
├── application                     # Casos de uso
│   ├── usecase/ProductService      # orquestra produto + saldo; transação read-only
│   ├── mapper/ProductMapper        # Product + saldo -> DTO
│   └── dto/ProductResponseDTO      # contrato de saída da API
├── infrastructure
│   ├── config/                     # Spring Security, CORS, propriedades
│   │   ├── SecurityConfig
│   │   ├── SecurityProperties
│   │   └── ApiKeyAuthenticationFilter
│   └── persistence/
│       ├── entity/                 # entidades JPA (ProductEntity, EstoqueEntity, EstoquePK)
│       ├── repository/             # Spring Data (JpaProductRepository, JpaEstoqueRepository, SaldoEstoqueView)
│       └── adapter/                # implementações das portas do domínio
└── presentation
    ├── controller/ProductController
    └── handler/GlobalExceptionHandler   # respostas de erro RFC 7807 (Problem Details)
```

| Camada | Responsabilidade | Depende de |
|---|---|---|
| `domain` | Modelo `Product` e portas de repositório | — (apenas tipos de paginação do Spring Data) |
| `application` | Casos de uso, combinação produto + saldo, DTO de saída | `domain` |
| `infrastructure` | JPA/Firebird, segurança, CORS | `domain` |
| `presentation` | HTTP: rotas, validação de entrada, tratamento de erros | `application` |

### Decisões de design

- **Saldo fora do produto**: `Product` não contém saldo. O saldo é buscado **em lote** (`EstoqueRepository.calcularSaldos`) e combinado no `ProductMapper`, evitando N+1 e reconstrução de objetos.
- **Consultas nativas**: a busca usa `CONTAINING` (Firebird) e o saldo usa agregação por último período — ambos expressos em SQL nativo com projeção tipada.
- **Somente leitura**: `ProductService` é `@Transactional(readOnly = true)` e `spring.jpa.open-in-view` está desligado.
- **Stateless**: sem sessão HTTP; cada requisição é autenticada pelo header `X-API-Key`.

---

## Fluxo de uma requisição

Busca por descrição (`GET /api/v1/produtos?descricao=...`):

```mermaid
sequenceDiagram
    autonumber
    participant C as Cliente
    participant F as ApiKeyAuthenticationFilter
    participant CT as ProductController
    participant S as ProductService
    participant PR as ProductRepositoryAdapter
    participant ER as EstoqueRepositoryAdapter
    participant DB as Firebird

    C->>F: GET /api/v1/produtos?descricao=descol<br/>X-API-Key: ****
    alt chave ausente ou inválida
        F-->>C: 401 Unauthorized
    end
    F->>CT: requisição autenticada
    CT->>CT: valida descricao (3..70 caracteres)
    CT->>S: findByDescricao("descol")
    S->>PR: findAtivosByDescricao("descol")
    PR->>DB: SELECT FIRST 20 ... CONTAINING ... ORDER BY DESCRICAO
    DB-->>PR: produtos
    alt nenhum produto
        S-->>CT: []
    else produtos encontrados
        S->>ER: calcularSaldos([ids])
        ER->>DB: SELECT saldo do último PERIODO por produto (IN ids)
        DB-->>ER: saldos
        S->>S: combina produto + saldo (0 se sem estoque)
        S-->>CT: List<ProductResponseDTO>
    end
    CT-->>C: 200 OK (JSON)
```

A listagem paginada segue o mesmo fluxo, com uma consulta paginada + `COUNT` no lugar da busca.

---

## Endpoints

Base URL: `http://localhost:8080`
Todas as rotas exigem o header **`X-API-Key`**.

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/api/v1/produtos?descricao={texto}` | Busca até 20 produtos **ativos** cuja descrição contém o texto |
| `GET` | `/api/v1/produtos?page={n}&size={n}` | Lista todos os produtos, paginado |

### 1. Buscar produtos por descrição

```
GET /api/v1/produtos?descricao={texto}
```

| Parâmetro | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `descricao` | query string | sim | 3 a 70 caracteres, não pode ser apenas espaços |

Comportamento:
- Busca por substring, **sem diferenciar maiúsculas/minúsculas**; `%` e `_` são tratados como texto literal.
- Retorna apenas produtos com `ATIVO = 'S'`, ordenados por descrição, no máximo **20**.
- Sem resultados: **`200 OK` com `[]`**.

Exemplo:

```bash
curl -H "X-API-Key: $API_KEY" \
  "http://localhost:8080/api/v1/produtos?descricao=descol"
```

Resposta `200 OK`:

```json
[
  {
    "idSequencial": 1,
    "idProduto": "1234567890123",
    "descricao": "DESCOLORANTE 50G",
    "precoCusto": 10.5000,
    "venda": 19.9900,
    "ativo": "S",
    "saldo": 15,
    "venda01": 1.00,
    "venda02": 2.00,
    "venda03": 3.00,
    "venda04": 4.00,
    "venda05": 5.00,
    "venda06": 6.00,
    "venda07": 7.00,
    "venda08": 8.00,
    "venda09": 9.00,
    "venda10": 10.00,
    "venda11": 11.00,
    "venda12": 12.00
  }
]
```

### 2. Listar produtos (paginado)

```
GET /api/v1/produtos?page={n}&size={n}
```

| Parâmetro | Tipo | Padrão | Regras |
|---|---|---|---|
| `page` | query (int) | `0` | índice da página, começando em 0 |
| `size` | query (int) | `20` | máximo `100` (valores maiores são limitados a 100) |

Comportamento:
- Inclui produtos ativos e inativos.
- Ordenação fixa por `descricao`, `idSequencial` (o parâmetro `sort` é ignorado).
- Cada item traz o `saldo` real do último período de estoque.

Exemplo:

```bash
curl -H "X-API-Key: $API_KEY" \
  "http://localhost:8080/api/v1/produtos?page=0&size=20"
```

Resposta `200 OK`:

```json
{
  "content": [
    { "idSequencial": 1, "idProduto": "1234567890123", "descricao": "DESCOLORANTE 50G", "saldo": 15, "...": "..." }
  ],
  "page": {
    "size": 20,
    "number": 0,
    "totalElements": 1,
    "totalPages": 1
  }
}
```

### Campos da resposta (`ProductResponseDTO`)

| Campo | Tipo | Origem (Firebird) | Descrição |
|---|---|---|---|
| `idSequencial` | integer | `PRODUTO.ID_SEQUENCIAL` | Chave primária |
| `idProduto` | string(13) | `PRODUTO.ID_PRODUTO` | Código do produto |
| `descricao` | string(70) | `PRODUTO.DESCRICAO` | Descrição |
| `precoCusto` | decimal | `PRODUTO.PRECO_CUSTO` | Preço de custo |
| `venda` | decimal | `PRODUTO.VENDA` | Preço de venda |
| `ativo` | `"S"` / `"N"` | `PRODUTO.ATIVO` | Situação |
| `saldo` | decimal (inteiro) | `ESTOQUE` | Saldo do último período; `0` se não houver estoque |
| `venda01` … `venda12` | decimal | `PRODUTO.VENDA_01` … `VENDA_12` | Vendas por mês |

---

## Autenticação e CORS

### API key

Toda requisição deve enviar o header:

```
X-API-Key: <valor de API_KEY>
```

- Chave ausente ou incorreta → `401 Unauthorized` (sem corpo).
- A comparação é feita em tempo constante.
- A chave deve ter **no mínimo 32 caracteres**; caso contrário a aplicação não sobe. Gere com:
  ```bash
  openssl rand -hex 32
  ```

> ⚠️ Uma API key enviada por um front-end no navegador fica visível para o usuário. Para expor a API publicamente a uma SPA, prefira autenticação de usuário com JWT (OAuth2 Resource Server). Sirva a API sempre via **HTTPS**.

### CORS

- Liberado apenas para as origens em `CORS_ALLOWED_ORIGINS` (lista separada por vírgula). Vazio = nenhuma origem.
- Métodos permitidos: `GET`. Headers permitidos: `X-API-Key`, `Content-Type`.
- Origem não autorizada → `403` no preflight.

---

## Erros

Erros seguem a **RFC 7807 (Problem Details)**, `Content-Type: application/problem+json`.

| Status | Quando |
|---|---|
| `400 Bad Request` | `descricao` inválida (menos de 3 / mais de 70 caracteres, em branco) |
| `401 Unauthorized` | `X-API-Key` ausente ou inválida |
| `403 Forbidden` | Preflight CORS de origem não autorizada |
| `404 Not Found` | Rota inexistente |
| `405 Method Not Allowed` | Método diferente de `GET` |
| `500 Internal Server Error` | Erro inesperado (registrado em log; sem detalhes internos na resposta) |

Exemplo (`500`):

```json
{
  "type": "about:blank",
  "title": "Erro interno",
  "status": 500,
  "detail": "Ocorreu um erro inesperado.",
  "instance": "/api/v1/produtos"
}
```

---

## Banco de dados

O schema é legado e **não é alterado** pela aplicação (`ddl-auto: validate`).

```mermaid
erDiagram
    PRODUTO ||--o{ ESTOQUE : "ID_PRODUTO"
    PRODUTO {
        INTEGER ID_SEQUENCIAL PK
        VARCHAR13 ID_PRODUTO
        VARCHAR70 DESCRICAO
        NUMERIC PRECO_CUSTO
        NUMERIC VENDA
        CHAR1 ATIVO
        NUMERIC VENDA_01_a_VENDA_12
    }
    ESTOQUE {
        VARCHAR13 ID_PRODUTO PK
        TIMESTAMP PERIODO PK
        NUMERIC SALDO_INICIAL
        NUMERIC ENTRADA
        NUMERIC SAIDA_ESTOQUE
        NUMERIC VAL_SAIDA_VENDA
    }
```

### Consultas executadas

| Operação | SQL | Por requisição |
|---|---|---|
| Busca por descrição | `SELECT FIRST 20 * FROM PRODUTO WHERE DESCRICAO CONTAINING :descricao AND ATIVO = 'S' ORDER BY DESCRICAO` | 1 |
| Listagem paginada | `SELECT ... FROM PRODUTO ORDER BY DESCRICAO, ID_SEQUENCIAL` com offset/limit + `SELECT COUNT(...)` | 2 |
| Saldos (em lote) | Último `PERIODO` de cada produto da página/busca (`IN (:ids)`) | 1 |

Cálculo do saldo (por produto, no período mais recente):

```
saldo = SALDO_INICIAL + ENTRADA − SAIDA_ESTOQUE − VAL_SAIDA_VENDA
```

- Colunas `NULL` são tratadas como `0` (`COALESCE`).
- O resultado é truncado para inteiro (`RoundingMode.DOWN`).
- Produtos sem registro em `ESTOQUE` retornam `saldo = 0`.

Índices recomendados (verifique o plano com `SET PLAN ON;` no `isql`):

```sql
CREATE INDEX IDX_PRODUTO_DESCRICAO ON PRODUTO (DESCRICAO);
CREATE DESCENDING INDEX IDX_ESTOQUE_PROD_PER_DESC ON ESTOQUE (ID_PRODUTO, PERIODO);
```

---

## Configuração

Toda configuração sensível vem de **variáveis de ambiente**.

| Variável | Obrigatória | Padrão | Descrição |
|---|---|---|---|
| `DB_URL` | sim* | — | URL JDBC, ex.: `jdbc:firebird://localhost:3050/C:/dados/caixa.fdb` |
| `DB_USERNAME` | sim | — | Usuário do banco (use um usuário **somente leitura**, não `SYSDBA`) |
| `DB_PASSWORD` | sim | — | Senha do banco |
| `API_KEY` | sim | — | Chave da API (mín. 32 caracteres) |
| `CORS_ALLOWED_ORIGINS` | não | vazio | Origens liberadas, separadas por vírgula |
| `DB_POOL_SIZE` | não | `10` | Tamanho máximo do pool de conexões |
| `SPRING_PROFILES_ACTIVE` | não | — | `dev` para desenvolvimento local |

\* No perfil `dev`, `DB_URL` tem um valor padrão local.

### Perfis

| Arquivo | Uso |
|---|---|
| `application.yml` | Configuração base (produção) |
| `application-dev.yml` | Desenvolvimento local: URL padrão do banco e log de SQL |
| `src/test/resources/application-test.yml` | Testes: H2, chave e origem de teste |

Usuário somente leitura no Firebird (exemplo):

```sql
CREATE USER PRODUCT_API PASSWORD '<senha-forte>';
GRANT SELECT ON PRODUTO TO USER PRODUCT_API;
GRANT SELECT ON ESTOQUE TO USER PRODUCT_API;
```

---

## Como executar

Pré-requisitos: **JDK 17+**, **Maven 3.9+** e acesso a um servidor Firebird com o banco.

```bash
# Linux / macOS / Git Bash
export DB_USERNAME=PRODUCT_API
export DB_PASSWORD=********
export API_KEY=$(openssl rand -hex 32)
export CORS_ALLOWED_ORIGINS=http://localhost:3000
export SPRING_PROFILES_ACTIVE=dev

mvn spring-boot:run
```

```powershell
# Windows PowerShell
$env:DB_USERNAME = "PRODUCT_API"
$env:DB_PASSWORD = "********"
$env:API_KEY = "<chave com 32+ caracteres>"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:3000"
$env:SPRING_PROFILES_ACTIVE = "dev"

mvn spring-boot:run
```

Gerar o JAR e executar:

```bash
mvn clean package
java -jar target/product-api-1.0.0.jar
```

---

## Testes

```bash
mvn verify
```

Os testes não precisam do Firebird.

| Suíte | Tipo | O que cobre |
|---|---|---|
| `unit/ProductServiceTest` | Unitário (Mockito) | Combinação produto + saldo, saldo padrão 0, lista vazia, paginação |
| `web/ProductControllerTest` | Web (`@WebMvcTest`) | 401 sem/ com chave inválida, CORS, validação 400, 404, 500, formato JSON |
| `repository/PersistenceAdaptersTest` | Persistência (`@DataJpaTest` + H2) | Último período, `NULL` no saldo, truncamento, paginação e ordenação |
| `contract/` (gerado) | Contrato (Spring Cloud Contract) | Contratos em `src/test/resources/contracts` |

> A consulta de busca por descrição usa sintaxe exclusiva do Firebird (`FIRST`, `CONTAINING`) e não é coberta pelos testes em H2 — valide-a contra o banco real.

Os contratos também geram o artefato `product-api-1.0.0-stubs.jar`, que consumidores podem usar com o Stub Runner.
