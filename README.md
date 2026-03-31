# Consent API Sample

API REST para gestão de consentimentos, construída com Spring Boot e MongoDB.

## Visão geral

Este projeto expõe operações para:

- criar consentimentos;
- listar consentimentos;
- consultar consentimento por ID;
- atualizar data de expiração;
- revogar consentimentos.

Além disso, o sistema registra histórico de alterações em uma coleção separada.

## Stack e tecnologias

- Java 21
- Spring Boot 3.5.x
- Spring Web
- Spring Data MongoDB
- Spring Validation (Jakarta Validation)
- Springdoc OpenAPI (Swagger UI)
- JUnit 5 + Mockito

## Estrutura do projeto

O código da aplicação está no módulo:

- `consents/`

Pacotes principais:

- `controller`: endpoints HTTP
- `service`: regras de negócio
- `repository`: acesso ao MongoDB
- `domain`: entidades persistidas
- `dto`: contratos de entrada/saída da API
- `exception`: tratamento global de erros
- `util`: validações e utilitários

## Pré-requisitos

- Java 21 instalado
- Maven 3.9+ (ou uso do Maven da sua IDE)
- MongoDB disponível em `localhost:27017`

## Configuração

As configurações principais estão em `consents/src/main/resources/application.yml`.

URI padrão do MongoDB:

`mongodb://admin:admin123@localhost:27017/consentsdb?authSource=admin`

## Como executar

No terminal, entre no módulo e rode:

```bash
cd consents
mvn spring-boot:run
```

A aplicação iniciará por padrão em:

- `http://localhost:8080`

## Banco de Dados (MongoDB)

O MongoDB é executado via Docker, utilizando um `docker-compose.yml` externo à aplicação.

Isso permite reutilizar a mesma instância de banco para múltiplos projetos.

### Subindo o MongoDB

No diretório onde está o `docker-compose.yml`, execute:

```bash
docker-compose up -d
```

## Documentação da API

Com a aplicação em execução:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Endpoints principais

Base: `/consents`

- `POST /consents` - cria um consentimento
- `GET /consents` - lista consentimentos
- `GET /consents/{id}` - busca consentimento por ID
- `PUT /consents/{id}` - atualiza a data de expiração
- `PATCH /consents/{id}/revoke` - revoga consentimento

### Exemplo de criação

Request:

```json
{
  "cpf": "52998224725",
  "expirationDate": "2030-06-15T10:00:00"
}
```

Resposta (exemplo):

```json
{
  "id": "11111111-2222-3333-4444-555555555555",
  "cpf": "***25",
  "status": "ACTIVE",
  "creationDate": "2026-03-30T09:00:00",
  "expirationDate": "2030-06-15T10:00:00"
}
```

## Regras de negócio relevantes

- CPF deve conter exatamente 11 dígitos e ser válido.
- A data de expiração não pode estar no passado.
- O endpoint de `PUT` não permite alteração de status.
- O status retornado considera expiração (consentimento pode tornar-se `EXPIRED` de forma efetiva).
- Histórico é registrado em `consent_history` para criação, atualização e revogação.

## Testes

Para executar os testes:

```bash
cd consents
mvn test
```
