# Raízes do Nordeste

API REST desenvolvida como projeto acadêmico da UNINTER, com foco na gestão de pedidos de uma rede de alimentação regional.

O sistema permite consultar unidades e cardápios, gerenciar estoque, realizar pedidos e simular pagamentos, acompanhando a atualização dos status dos pedidos.

## Tecnologias utilizadas

-   Java 21
    
-   Spring Boot
    
-   Spring Security
    
-   Spring Data JPA / Hibernate
    
-   MySQL
    
-   Flyway
    
-   Maven
    
-   JWT
    
-   Swagger / OpenAPI
    
-   JUnit 5
    
-   Mockito
    
-   MockMvc
    

## Funcionalidades

-   Cadastro de usuários e autenticação.
    
-   Autorização baseada em perfis de acesso.
    
-   Consulta de unidades e cardápios.
    
-   Consulta e movimentação de estoque.
    
-   Criação e consulta de pedidos.
    
-   Reserva de estoque durante a criação do pedido.
    
-   Simulação de pagamentos.
    
-   Controle de idempotência nos pagamentos.
    
-   Atualização e cancelamento de pedidos.
    
-   Registro de auditoria.
    
-   Validação de dados e tratamento padronizado de erros.
    

## Banco de dados

O projeto utiliza MySQL para persistência dos dados e Flyway para controle e versionamento das migrations.

O Hibernate utiliza `ddl-auto=validate`, deixando a criação e atualização do esquema sob responsabilidade do Flyway.

## Execução local

### Pré-requisitos

-   Java 21
    
-   MySQL
    
-   Maven
    

### Configuração

Crie um banco de dados chamado `raizes_nordeste` no MySQL.

Configure as seguintes variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `DB_USER` | Usuário do MySQL |
| `RAIZES_DB_PASSWORD` | Senha do MySQL |
| `RAIZES_JWT_SECRET` | Segredo utilizado na assinatura dos tokens JWT |

A aplicação carrega opcionalmente as variáveis de um arquivo `.env`, localizado na raiz do projeto.

### Executar a aplicação
Na raiz do projeto, execute:

```bash
mvn spring-boot:run
```

A aplicação estará disponível em:

```text
http://localhost:8080
```

## Testes automatizados

O projeto possui testes automatizados utilizando JUnit 5, Mockito e MockMvc.

Para executar todos os testes:

```
mvn test
```

## Documentação da API

A documentação dos endpoints é disponibilizada por meio do Swagger/OpenAPI.

Após iniciar a aplicação, acesse:

```
http://localhost:8080/swagger-ui/index.html
```

## Segurança

A API utiliza Spring Security e autenticação baseada em JWT, com controle de acesso conforme os perfis dos usuários.

As senhas são armazenadas utilizando hash BCrypt.

## Projeto acadêmico

Desenvolvido como parte do Projeto Multidisciplinar da graduação em Análise e Desenvolvimento de Sistemas – UNINTER.
