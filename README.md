# API de Tabela Tarifária de Água

API REST para gerenciar e calcular tarifas de água com base em **categorias de consumidores** e **faixas progressivas de consumo**. O sistema é totalmente parametrizável: as tarifas e faixas vivem no banco de dados, permitindo ajustes sem alteração de código.

## Deploy / Demo

| Recurso | URL |
|---------|-----|
| 🌐 Aplicação web (frontend) | https://tarifa-agua-front.vercel.app |
| 🔌 API (backend) | https://tarifa-agua.onrender.com |

- **Backend:** hospedado no **Render** (Docker), com **PostgreSQL** gerenciado. O schema e os dados de exemplo são criados automaticamente pelo Flyway no deploy.
- **Frontend:** hospedado na **Vercel**, consumindo a API acima.

> Observação: o backend está no plano gratuito do Render, que hiberna após períodos de inatividade. A primeira requisição pode levar alguns segundos enquanto o serviço "acorda".

## Stack Tecnológica

- **Java 21**
- **Spring Boot 4.1.0** (Spring Web, Spring Data JPA, Bean Validation)
- **PostgreSQL 16**
- **Flyway** (versionamento e criação do schema)
- **Maven** (build, via wrapper `mvnw`)

## Conceitos de Negócio

### Categorias (fixas)
`COMERCIAL`, `INDUSTRIAL`, `PARTICULAR`, `PUBLICO`

### Faixas de consumo
A cobrança é **progressiva**: cada faixa tem um intervalo `[inicio, fim]` (em m³) e um valor unitário (R$/m³). Exemplo:

| Faixa | Intervalo | Valor |
|-------|-----------|-------|
| 1 | 0 a 10 m³ | R$ 1,00 |
| 2 | 11 a 20 m³ | R$ 2,00 |
| 3 | 21 a 30 m³ | R$ 3,00 |
| 4 | 31 a 99999 m³ | R$ 4,00 |

### Regras de validação das faixas
- **Ordem válida:** `inicio < fim`
- **Cobertura completa:** a primeira faixa deve iniciar em `0`
- **Não sobreposição:** faixas não podem se cruzar
- **Cobertura suficiente:** faixas contíguas, sem lacunas

---

## Pré-requisitos

- **JDK 21**
- **PostgreSQL 16** em execução
- (Maven não é necessário instalar — use o wrapper `./mvnw` / `mvnw.cmd`)

## Configuração do Banco de Dados

1. Com o PostgreSQL rodando, crie o banco:

   ```sql
   CREATE DATABASE tarifa_agua;
   ```

2. A aplicação lê a conexão por variáveis de ambiente, com *fallback* para o ambiente local:

   | Variável | Padrão (local) |
   |----------|----------------|
   | `DB_URL` | `jdbc:postgresql://localhost:5432/tarifa_agua` |
   | `DB_USERNAME` | `postgres` |
   | `DB_PASSWORD` | `postgres` |
   | `PORT` | `8080` |

   Se o seu PostgreSQL usar outro usuário/senha, defina essas variáveis.

3. **O schema é criado automaticamente pelo Flyway** no primeiro start (migrations em `src/main/resources/db/migration`). Não é preciso rodar SQL manualmente.
   - `V1` cria as tabelas e constraints.
   - `V2` insere uma tabela tarifária de exemplo (seed) com as 4 categorias.

## Como Executar

```bash
# Linux/Mac
./mvnw spring-boot:run

# Windows (PowerShell)
.\mvnw.cmd spring-boot:run
```

A aplicação sobe em `http://localhost:8080`.

> Se a porta 8080 estiver ocupada, defina outra antes de subir, ex.: `PORT=8081`.

---

## Endpoints

Base: `http://localhost:8080`

### 1. Criar tabela tarifária
`POST /api/tabelas-tarifarias`

**Request:**
```json
{
  "nome": "Tabela Tarifaria 2026",
  "dataVigencia": "2026-01-01",
  "categorias": [
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0,  "fim": 10,    "valorUnitario": 1.00 },
        { "inicio": 11, "fim": 20,    "valorUnitario": 2.00 },
        { "inicio": 21, "fim": 30,    "valorUnitario": 3.00 },
        { "inicio": 31, "fim": 99999, "valorUnitario": 4.00 }
      ]
    }
  ]
}
```

**Response `201 Created`:**
```json
{
  "id": 1,
  "nome": "Tabela Tarifaria 2026",
  "dataVigencia": "2026-01-01",
  "ativo": true,
  "categorias": [
    {
      "categoria": "INDUSTRIAL",
      "faixas": [
        { "inicio": 0, "fim": 10, "valorUnitario": 1.00 },
        { "inicio": 11, "fim": 20, "valorUnitario": 2.00 },
        { "inicio": 21, "fim": 30, "valorUnitario": 3.00 },
        { "inicio": 31, "fim": 99999, "valorUnitario": 4.00 }
      ]
    }
  ]
}
```

### 2. Listar tabelas tarifárias
`GET /api/tabelas-tarifarias`

Retorna `200 OK` com a lista de tabelas **ativas** e suas configurações.

### 3. Excluir tabela tarifária
`DELETE /api/tabelas-tarifarias/{id}`

Retorna `204 No Content`. A exclusão é **lógica** (soft delete): o registro é marcado como inativo e deixa de ser usado em listagens e cálculos. Excluir um id inexistente retorna `404`.

### 4. Calcular valor a pagar
`POST /api/calculos`

O cálculo usa a **tabela ativa mais recente** (por data de vigência) para a categoria informada.

**Request:**
```json
{
  "categoria": "INDUSTRIAL",
  "consumo": 18
}
```

**Response `200 OK`:**
```json
{
  "categoria": "INDUSTRIAL",
  "consumoTotal": 18,
  "valorTotal": 26.00,
  "detalhamento": [
    {
      "faixa": { "inicio": 0, "fim": 10 },
      "m3Cobrados": 10,
      "valorUnitario": 1.00,
      "subtotal": 10.00
    },
    {
      "faixa": { "inicio": 11, "fim": 20 },
      "m3Cobrados": 8,
      "valorUnitario": 2.00,
      "subtotal": 16.00
    }
  ]
}
```

---

## Tratamento de Erros

Erros retornam um JSON padronizado:

```json
{
  "timestamp": "2026-01-01T12:00:00Z",
  "status": 400,
  "erro": "Bad Request",
  "mensagens": ["A cobertura da categoria PUBLICO deve iniciar em 0 m3"]
}
```

| Situação | Status |
|----------|--------|
| Dados inválidos / regra de negócio violada | `400` |
| Recurso não encontrado | `404` |

## Como Testar

Após subir a aplicação (a seed `V2` já cria uma tabela de exemplo), você pode testar imediatamente:

```bash
# Listar (já vem populado pela seed)
curl http://localhost:8080/api/tabelas-tarifarias

# Calcular (Industrial, 18 m3 -> R$ 26,00)
curl -X POST http://localhost:8080/api/calculos \
  -H "Content-Type: application/json" \
  -d '{"categoria":"INDUSTRIAL","consumo":18}'
```

Ou importe os exemplos acima em uma ferramenta como **Insomnia** / **Postman**.

## Demonstração de Parametrização

As tarifas vivem no banco. Alterar o valor de uma faixa diretamente no banco reflete automaticamente no cálculo, **sem alterar código**:

```sql
UPDATE faixa_consumo SET valor_unitario = 0.90
WHERE inicio = 0
  AND categoria_id = (SELECT id FROM categoria_tarifaria WHERE categoria = 'PARTICULAR' LIMIT 1);
```

O próximo cálculo para `PARTICULAR` já usará o novo valor.

## Estrutura do Projeto

```
com.ruan.tarifaagua
├── controller    # endpoints REST
├── service       # regras de negócio (CRUD, validação, cálculo)
├── repository    # acesso a dados (Spring Data JPA)
├── domain        # entidades JPA + enum Categoria
├── dto           # objetos de entrada (request) e saída (response)
├── exception     # exceções de negócio + handler global
└── config        # configuração de CORS
```
