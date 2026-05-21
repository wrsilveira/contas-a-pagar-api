# API de Gestão de Contas a Pagar

API REST desenvolvida para o **Desafio Técnico Totvs** — gestão de contas a pagar com processamento assíncrono de CSV, autenticação JWT e arquitetura em camadas (DDD).

## Stack

- Java 17 + Spring Boot 3.3
- PostgreSQL + Flyway
- Spring Data JPA
- RabbitMQ
- Spring Security + JWT
- OpenAPI (Swagger)
- Docker Compose

## Arquitetura

```
domain/          → Entidades, invariantes, interfaces de repositório
application/     → Casos de uso, DTOs, portas (ex: publicador CSV)
infrastructure/  → JPA, RabbitMQ, Security, Controllers REST
```

**Validações em camadas:**

| Camada            | Responsabilidade                                          |
|-------------------|-----------------------------------------------------------|
| Bean Validation   | Contrato HTTP (campos obrigatórios, formatos)             |
| Application       | Regras de fluxo (fornecedor existe, período do relatório) |
| Domain            | Invariantes (valor > 0, transições de situação)           |

**Performance JPA:** listagem de contas usa `JOIN FETCH` do fornecedor para evitar N+1.

**Importação CSV:** upload retorna protocolo imediatamente; consumer RabbitMQ processa linha a linha com registro de erros parciais.

## Executar com Docker

```bash
cd contas-a-pagar-api
docker compose up --build
```

Serviços:

| Serviço             | URL                                   |
|---------------------|---------------------------------------|
| API                 | http://localhost:8080                 |
| Swagger             | http://localhost:8080/swagger-ui.html |
| RabbitMQ Management | http://localhost:15672 (guest/guest)  |

Credenciais padrão: `admin` / `admin123`

## Exemplos de uso

### 1. Autenticação

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

AUTH="Authorization: Bearer $TOKEN"
```

### 2. Criar fornecedor

```bash
curl -s -X POST http://localhost:8080/api/v1/fornecedores \
  -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"nome":"Fornecedor ABC"}'
```

### 3. Criar conta

```bash
curl -s -X POST http://localhost:8080/api/v1/contas \
  -H "Content-Type: application/json" -H "$AUTH" \
  -d '{
    "dataVencimento": "2026-06-15",
    "valor": 350.00,
    "descricao": "Material de escritório",
    "fornecedorId": 1
  }'
```

### 4. Listar contas (filtros + paginação)

```bash
curl -s "http://localhost:8080/api/v1/contas?vencimentoDe=2026-06-01&vencimentoAte=2026-12-31&descricao=material&page=0&size=10" \
  -H "$AUTH"
```

### 5. Alterar situação

```bash
curl -s -X PATCH "http://localhost:8080/api/v1/contas/{id}/situacao" \
  -H "Content-Type: application/json" -H "$AUTH" \
  -d '{"situacao":"PAGO","dataPagamento":"2026-06-10"}'
```

### 6. Relatório de pagamentos

```bash
curl -s "http://localhost:8080/api/v1/contas/relatorio/pagamentos?dataInicio=2026-01-01&dataFim=2026-12-31" \
  -H "$AUTH"
```

### 7. Importação CSV assíncrona

Formato do CSV (`;` como separador):

```
data_vencimento;valor;descricao;fornecedor_id
2026-06-10;250.50;Conta de luz;1
2026-06-10;100.10;Conta de agua;1
```

```bash
# Enviar arquivo
curl -s -X POST http://localhost:8080/api/v1/importacoes/csv \
  -H "$AUTH" -F "arquivo=@exemplos/contas.csv"

# Consultar protocolo retornado
curl -s http://localhost:8080/api/v1/importacoes/{protocolo} -H "$AUTH"
```

## Testes unitários

```bash
mvn test
```

Testes focados nas **regras de negócio do domínio** (`ContaTest`).

## Desenvolvimento local (sem Docker da API)

```bash
docker compose up postgres rabbitmq -d
mvn spring-boot:run
```

## Decisões arquiteturais

1. **DDD pragmático:** domínio rico com invariantes na entidade `Conta`; infraestrutura implementa portas definidas no domínio/aplicação.
2. **RabbitMQ:** desacoplamento do upload HTTP do processamento batch; falhas por linha não interrompem o lote inteiro.
3. **Records nos DTOs:** imutabilidade e clareza nos contratos da API.
4. **ProblemDetail (RFC 7807):** respostas de erro padronizadas.
5. **JWT stateless:** adequado para API REST sem sessão servidor.
