# GerenciadorEstoque — Arquitetura de Microsserviços

Sistema de gerenciamento de estoque em arquitetura de microsserviços com **Spring Boot 3.5.4**, **Spring Cloud 2025.0.2** (Eureka + Gateway + OpenFeign + Resilience4j), autenticação **JWT** centralizada no API Gateway, migrations com **Flyway**, bancos isolados por domínio (*Database-per-Service*) e **frontend desacoplado**.

## Estrutura do Projeto

| Módulo | Porta | Responsabilidade | Banco de Dados (local) |
| :--- | :---: | :--- | :--- |
| `discovery-server` | `8761` | Service Discovery (Netflix Eureka) | — |
| `api-gateway` | `8080` | Roteamento único, CORS e validação JWT | — |
| `usuario-service` | `8081` | Cadastro, login com emissão JWT e gestão de usuários | `./data/usuario/usuario_db` |
| `produto-service` | `8082` | Produtos, categorias, controle otimista (`@Version`) e saldo | `./data/produto/produto_db` |
| `fornecedor-service` | `8083` | Gestão de fornecedores | `./data/fornecedor/fornecedor_db` |
| `movimentacao-service` | `8084` | Registro de entradas/saídas via OpenFeign + Resilience4j | `./data/movimentacao/movimentacao_db` |
| `frontend` | `5500` | Interface web completa (`login`, `dashboard`, `produtos`, `categorias`, `fornecedores`, `movimentacoes`, `usuarios`) | — |

## Recursos de Arquitetura

- **Segurança JWT**: `usuario-service` assina tokens via JJWT; `api-gateway` valida todas as rotas protegidas (`Authorization: Bearer <token>`) e propaga `X-User-Id` e `X-User-Email`. Rotas públicas: `POST /usuarios/login`, `POST /usuarios` e `OPTIONS`.
- **Migrations Versionadas (Flyway)**: Scripts SQL (`V1__init.sql`, `V2__add_produto_version.sql`) com `spring.jpa.hibernate.ddl-auto=validate` e `baseline-on-migrate=true`.
- **Resiliência e Concorrência**: `Resilience4j` (Circuit Breaker + Timeout + FallbackFactory) nas chamadas OpenFeign e `@Version` em `Produto` para evitar conflitos concorrentes de saldo.
- **Observabilidade**: `micrometer-tracing-bridge-brave` com `traceId`/`spanId` nos logs e endpoints `/actuator/{health,info,metrics}`.

## Como Executar

### 1. Compilar, rodar todos os testes e gerar os JARs

```bash
./mvnw clean package
```

### 2. Executar tudo via Docker Compose (PostgreSQL por serviço)

```bash
docker compose up -d --build
```

*(Opcional: copie `.env.example` para `.env` para personalizar `JWT_SECRET`, `DB_USER` e `DB_PASSWORD`.)*

- **Frontend**: `http://localhost:5500/html/login.html`
- **API Gateway**: `http://localhost:8080`
- **Eureka Dashboard**: `http://localhost:8761`
