# Raízes do Nordeste — API Back-end

API REST desenvolvida para o Projeto Multidisciplinar (trilha Back-end) do curso de Análise e Desenvolvimento de Sistemas da UNINTER.

A API atende a rede de lanchonetes Raízes do Nordeste e entrega o **Fluxo A** de ponta a ponta:
**Pedido → Pagamento simulado (mock) → Atualização de status**, com estoque por unidade, registro do canal de origem do pedido (`canalPedido`), autenticação JWT com perfis e auditoria das ações sensíveis.

- **Repositório:** <https://github.com/arianewelke/raizesdonordeste>
- **Swagger (com a API rodando):** <http://localhost:8080/swagger-ui/index.html>
- **OpenAPI em JSON:** <http://localhost:8080/v3/api-docs>
- **Coleção Postman:** [`postman/raizes-nordeste.postman_collection.json`](postman/raizes-nordeste.postman_collection.json)

## Tecnologias

| Item | Versão / uso |
|---|---|
| Java | 21 |
| Spring Boot | 4.1.3 (Web MVC, Security, Data JPA, Validation, OAuth2 Resource Server) |
| Banco de dados | MySQL 8.4 |
| Migrations | Flyway (`src/main/resources/db/migration`) |
| Autenticação | JWT (HS256), senhas com BCrypt |
| Documentação | springdoc-openapi (Swagger UI) |
| Testes | JUnit 5, Mockito, MockMvc, coleção Postman/Newman |
| Build | Maven (wrapper `mvnw` incluído no projeto) |
| Contêineres | Docker e Docker Compose |

## Funcionalidades

- Cadastro de clientes com registro de consentimento LGPD e login com JWT.
- Perfis de acesso: `CLIENTE`, `ATENDENTE`, `COZINHA` e `GERENTE`.
- Listagem de unidades e cardápio por unidade (só produtos ofertados e com saldo).
- Estoque por unidade: consulta, entrada e saída com motivo obrigatório.
- Criação de pedidos com `canalPedido` obrigatório (`APP`, `TOTEM`, `BALCAO`, `PICKUP`, `WEB`), validação de itens e reserva de estoque por 15 minutos.
- Listagem de pedidos com filtros por canal, status e unidade, paginada com `page` e `limit`.
- Pagamento simulado com cenários de aprovação, recusa e timeout, e chave de idempotência contra cobrança duplicada.
- Avanço de status: `AGUARDANDO_PAGAMENTO → CONFIRMADO → EM_PREPARO → PRONTO → RETIRADO`, além de `CANCELADO`.
- Auditoria de criação, mudança de status e cancelamento de pedido, pagamentos e ajustes de estoque.
- Erros sempre no mesmo formato JSON.

## Estrutura do projeto

```text
src/main/java/com/arianewelke/raizesdonordeste
├── controller/    API: rotas, autorização por perfil e documentação Swagger
├── service/       Aplicação: regras de negócio e orquestração dos casos de uso
├── entity/        Domínio: entidades JPA e enums (StatusPedido, CanalPedido...)
├── repository/    Infraestrutura: acesso ao banco (Spring Data JPA)
├── integration/   Infraestrutura: gateway de pagamento simulado (mock)
├── model/dto/     Contratos de entrada e saída (request/response)
├── exception/     Erro padronizado e tratamento global de exceções
└── config/        Segurança, JWT, OpenAPI e carga inicial de usuários
src/main/resources/db/migration   Migrations Flyway (V1 tabelas, V2 dados iniciais, V3 status RETIRADO)
postman/                          Coleção de testes da API
```

## Pré-requisitos

Escolha **uma** das formas de execução:

- **Opção A, com Docker (recomendada):** Docker Desktop com Docker Compose. Não precisa de Java nem de MySQL instalados.
- **Opção B, local:** Java 21 e MySQL 8 rodando na porta 3306. O Maven não precisa estar instalado: o projeto traz o Maven Wrapper (`mvnw`), que baixa as dependências na primeira execução.

Para rodar a coleção pelo terminal (opcional): Node.js 18 ou superior, para usar o Newman.

## Variáveis de ambiente

A configuração sensível fica fora do código. Copie o modelo e ajuste os valores:

```powershell
Copy-Item .env.example .env
```

No Linux ou macOS: `cp .env.example .env`.

| Variável | Descrição |
|---|---|
| `DB_USER` | Usuário do MySQL (com Docker, use `root`) |
| `RAIZES_DB_PASSWORD` | Senha do MySQL (com Docker, é a senha de root criada no contêiner) |
| `RAIZES_JWT_SECRET` | Segredo de assinatura dos tokens JWT, com **32 caracteres ou mais** |

O arquivo `.env` está no `.gitignore` e não deve ser versionado. A aplicação lê o `.env` da raiz do projeto, e o Docker Compose também.

## Como executar

### Opção A: tudo com Docker (recomendada)

```powershell
docker compose up -d --build
```

O Compose sobe o MySQL 8.4 e a API. A API só inicia depois que o banco fica saudável. Na primeira execução, o build da imagem baixa as dependências e pode levar alguns minutos.

- API: <http://localhost:8080>
- Swagger: <http://localhost:8080/swagger-ui/index.html>
- MySQL do contêiner, para ferramentas como o Workbench: `localhost:3307`, usuário `root`

Para acompanhar o log e para parar:

```powershell
docker compose logs -f app
```

```powershell
docker compose down
```

Para apagar também o banco e começar do zero: `docker compose down -v`.

### Opção B: local, com MySQL instalado

1. Crie o banco vazio:

   ```sql
   CREATE DATABASE raizes_nordeste;
   ```

2. Preencha o `.env` com o usuário e a senha do seu MySQL.
3. Inicie a API na raiz do projeto:

   ```powershell
   .\mvnw spring-boot:run
   ```

   No Linux ou macOS: `./mvnw spring-boot:run`.

A API sobe em <http://localhost:8080>.

## Banco de dados, migrations e seed

Não é preciso rodar scripts manualmente. Ao iniciar, a aplicação executa o Flyway, que cria as tabelas e carrega os dados iniciais. O Hibernate apenas valida o esquema (`ddl-auto=validate`).

| Migration | Conteúdo |
|---|---|
| `V1__criar_tabelas.sql` | Tabelas `usuario`, `unidade`, `produto`, `estoque`, `pedido`, `item_pedido`, `pagamento` e `auditoria_log`, com chaves, restrições `CHECK` e índices únicos |
| `V2__seed_dados_iniciais.sql` | Unidades, produtos e estoque de cada unidade |
| `V3__status_retirado.sql` | Troca o status final `ENTREGUE` por `RETIRADO` |

Com `app.seed.enabled=true` (padrão), a classe `DataInitializer` cria os usuários de teste, se ainda não existirem.

### Usuários de teste

Todos usam a senha **`Senha@123`**. São dados fictícios, apenas para avaliação.

| Perfil | E-mail | O que pode fazer |
|---|---|---|
| CLIENTE | `cliente@raizes.com` | Criar, consultar, pagar e cancelar os próprios pedidos |
| ATENDENTE | `atendente@raizes.com` | Criar pedidos no balcão, registrar a retirada (`RETIRADO`), cancelar |
| COZINHA | `cozinha@raizes.com` | Avançar para `EM_PREPARO` e `PRONTO`, ajustar e consultar estoque |
| GERENTE | `gerente@raizes.com` | Todas as ações acima e consulta da auditoria |

Um novo cadastro pelo `POST /usuarios` sempre recebe o perfil `CLIENTE`.

### Unidades, produtos e estoque iniciais

| Unidade | Cidade | Observação para os testes |
|---|---|---|
| 1 - Raízes Boa Viagem | Recife | Cozinha completa. Suco de cajá (produto 5) com saldo 0 |
| 2 - Raízes Aldeota | Fortaleza | Canjica junina (produto 7) **não ofertada** na unidade |
| 3 - Raízes Centro (formato reduzido) | Caruaru | Só 3 produtos. Tapioca de queijo coalho (produto 1) com saldo **1** |

Produtos: 1 Tapioca de queijo coalho (R$ 12,50), 2 Tapioca de carne de sol (R$ 16,90), 3 Cuscuz recheado com frango (R$ 14,00), 4 Bolo de macaxeira (R$ 8,50), 5 Suco de cajá (R$ 7,00), 6 Café coado (R$ 4,50) e 7 Canjica, sazonal junina (R$ 9,00).

## Documentação da API (Swagger)

Com a API rodando, acesse <http://localhost:8080/swagger-ui/index.html>.

1. Execute `POST /auth/login` com um dos usuários de teste.
2. Copie o valor de `accessToken`.
3. Clique em **Authorize** e cole o token.

### Principais endpoints

| Método e rota | Perfis | Finalidade |
|---|---|---|
| `POST /usuarios` | público | Cadastrar cliente (com consentimento LGPD) |
| `POST /auth/login` | público | Autenticar e receber o token |
| `GET /usuarios/me` | autenticado | Dados do usuário logado |
| `GET /unidades` | autenticado | Listar unidades |
| `GET /unidades/{id}/cardapio` | autenticado | Cardápio da unidade |
| `GET /unidades/{id}/estoque` | COZINHA, GERENTE | Estoque da unidade |
| `PATCH /unidades/{unidadeId}/estoque/{produtoId}` | COZINHA, GERENTE | Entrada ou saída de estoque |
| `POST /pedidos` | CLIENTE, ATENDENTE, GERENTE | Criar pedido |
| `GET /pedidos?canalPedido=&status=&unidadeId=&page=&limit=` | autenticado | Listar pedidos (o cliente vê só os seus) |
| `GET /pedidos/{id}` | autenticado | Consultar pedido |
| `PATCH /pedidos/{id}/status` | COZINHA, ATENDENTE, GERENTE | Avançar o status |
| `POST /pedidos/{id}/cancelamento` | CLIENTE, ATENDENTE, GERENTE | Cancelar (só antes do preparo) |
| `POST /pagamentos` | CLIENTE, ATENDENTE, GERENTE | Solicitar pagamento ao gateway simulado |
| `GET /auditoria?acao=` | GERENTE | Consultar a auditoria |

### Pagamento simulado

O campo opcional `simulacao` escolhe a resposta do gateway mock: `APROVAR` (padrão), `RECUSAR` ou `TIMEOUT`.

| Resultado | Status HTTP | Efeito |
|---|---|---|
| Aprovado | 201 | Baixa o estoque e o pedido passa para `CONFIRMADO` |
| Recusado | 422 (`PAGAMENTO_RECUSADO`) | Tentativa registrada; o pedido continua aguardando pagamento |
| Sem resposta | 504 (`GATEWAY_TIMEOUT`) | Tentativa registrada; pode tentar de novo com outra chave |

Repetir a mesma `chaveIdempotencia` devolve o resultado já registrado, sem cobrar de novo.

### Padrão de erro

Todas as falhas usam o mesmo formato:

```json
{
  "error": "ESTOQUE_INSUFICIENTE",
  "message": "Não há quantidade suficiente para um ou mais itens.",
  "details": [{ "field": "itens", "issue": "Tapioca de queijo coalho: disponível 1" }],
  "timestamp": "2026-12-16T14:30:00Z",
  "path": "/pedidos"
}
```

| Status | Quando ocorre |
|---|---|
| 401 | Token ausente, inválido ou expirado; e-mail ou senha incorretos |
| 403 | Perfil sem permissão para a ação |
| 404 | Recurso ou rota inexistente, ou pedido de outro cliente |
| 405 / 415 | Método HTTP não suportado / corpo que não é JSON |
| 409 | Regra de negócio: estoque insuficiente, produto indisponível, transição de status inválida, pedido já pago, e-mail já cadastrado |
| 422 | Dados inválidos: campo obrigatório ausente, formato ou valor inválido, pagamento recusado |
| 504 | Gateway de pagamento sem resposta |

## Testes

### Testes automatizados (JUnit 5, Mockito e MockMvc)

```powershell
.\mvnw test
```

No Linux ou macOS: `./mvnw test`.

Os testes de serviço e de controller não precisam de banco. O teste `RaizesdonordesteApplicationTests` sobe a aplicação completa e precisa de um MySQL acessível com as credenciais do `.env`:

- **Opção B (MySQL local na 3306):** basta rodar o comando acima.
- **Opção A (MySQL do Docker na 3307):** com o Compose no ar, aponte para a porta 3307 antes de rodar:

  ```powershell
  $env:SPRING_DATASOURCE_URL = "jdbc:mysql://localhost:3307/raizes_nordeste"
  ```

  ```powershell
  .\mvnw test
  ```

### Coleção Postman

Arquivo: `postman/raizes-nordeste.postman_collection.json`, com 60 requisições em pastas e verificações automáticas (`pm.test`) em todas elas.

| Pasta | O que cobre |
|---|---|
| 01 - Auth | Login dos 4 perfis (guarda os tokens), senha errada (401), e-mail inválido (422), acesso sem token e com token inválido (401) |
| 02 - Cadastro e LGPD | Cadastro com consentimento, e-mail duplicado (409), campo obrigatório ausente (422), tentativa de virar GERENTE |
| 03 - Unidades, cardápio e estoque | Paginação, cardápio, unidade inexistente (404), entrada e saída de estoque, quantidade inválida (422), perfil sem permissão (403) |
| 04 - Pedidos | Pedido válido (201), `canalPedido` ausente ou inválido (422), unidade ou produto inexistente (404), estoque insuficiente e produto indisponível (409), filtro por canal |
| 05 - Pagamento (mock) | Recusa (422), timeout (504), aprovação (201), idempotência, pedido já pago (409) |
| 06 - Status do pedido | Sequência `EM_PREPARO → PRONTO → RETIRADO`, etapa pulada (409), perfil errado (403) |
| 07 - Cancelamento | Cancelamento antes do pagamento e tentativa de pagar pedido cancelado (409) |
| 08 - Auditoria | Registros de criação, status e cancelamento do pedido testado; acesso negado à cozinha |
| 09 - Erros gerais | Rota inexistente (404), método não suportado (405), corpo que não é JSON (415) |

**Como executar:**

1. Suba a API (Opção A ou B). As migrations e o seed já preparam o banco.
2. No Postman: **Import** → selecione o arquivo da coleção.
3. Confira a variável de coleção `baseUrl` (padrão `http://localhost:8080`).
4. Rode a coleção inteira, **na ordem**, pelo **Run collection** (Collection Runner).

Não é preciso copiar tokens: a pasta **01 - Auth** faz login com os usuários do seed e guarda os tokens em variáveis da coleção. Os IDs de pedido e as chaves de idempotência também são gerados durante a execução, então a coleção pode ser rodada mais de uma vez no mesmo banco.

Pelo terminal, com o Newman:

```powershell
npx newman run postman/raizes-nordeste.postman_collection.json
```

Se a API estiver em outra porta, acrescente `--env-var baseUrl=http://localhost:PORTA`.

## Segurança e LGPD

- Senhas armazenadas com hash BCrypt; nenhuma resposta da API devolve senha ou hash.
- Token JWT com validade de 1 hora; perfil do usuário no token e verificação de permissão em cada endpoint.
- O cliente só acessa os próprios pedidos; pedido de outra pessoa responde 404.
- Dados pessoais coletados apenas para a finalidade da conta: nome, e-mail e senha (hash). O consentimento LGPD é registrado com data e hora.
- Segredos (senha do banco e chave do JWT) ficam em variáveis de ambiente, fora do repositório.
- Ações sensíveis ficam registradas na tabela `auditoria_log` com usuário, valores antes e depois e data.

## Projeto acadêmico

Desenvolvido como parte do Projeto Multidisciplinar do curso de Análise e Desenvolvimento de Sistemas da UNINTER.
