# API REST para Gerenciamento de Produtos

API REST de cadastro, consulta, atualização e exclusão de produtos, desenvolvida com Java 21 e Spring Boot.

## Tecnologias

Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Bean Validation, PostgreSQL, Flyway, Actuator, Springdoc OpenAPI, Maven, Docker Compose, JUnit, Mockito e Testcontainers.

## Requisitos

- JDK 21.
- Docker Engine e Docker Compose v2 para execução integrada e testes de integração.
- Maven Wrapper incluído no repositório.

## Execução com Docker Compose

Crie a configuração local e substitua a senha de exemplo por uma senha forte:

    cp .env.example .env

O arquivo .env é ignorado pelo Git e não deve ser versionado.

Empacote e inicie os serviços:

    ./mvnw clean package
    docker compose up --build

O Compose aguarda o healthcheck do PostgreSQL antes de iniciar a aplicação. A API ficará disponível em http://localhost:8080.

Por padrão, a aplicação inicia sem inserir dados demonstrativos. Para habilitar explicitamente a carga fictícia no ambiente local:

    SPRING_PROFILES_ACTIVE=demo docker compose up --build

O perfil `demo` insere cinco produtos de exemplo e evita reinseri-los em inicializações posteriores enquanto seus nomes permanecerem cadastrados. A carga não é ativada sem o perfil e é desabilitada quando `prod` ou `production` estiver ativo. Não habilite o perfil `demo` em ambientes de produção.

Para encerrar:

    docker compose down

Os dados permanecem no volume nomeado. Use docker compose down -v somente quando a remoção dos dados persistidos for intencional.

## Execução local

Configure as variáveis de ambiente DB_URL, DB_USERNAME e DB_PASSWORD. A URL padrão é jdbc:postgresql://localhost:5432/produto; o usuário padrão é postgres e a senha deve ser definida no ambiente.

Execute normalmente, sem carga demonstrativa:

    ./mvnw spring-boot:run

Para iniciar com os cinco produtos fictícios de demonstração, habilite explicitamente o perfil `demo`:

    SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run

O schema é gerenciado pelo Flyway durante a inicialização.

## API

Base URL: http://localhost:8080

| Método | Endpoint | Sucesso | Descrição |
|---|---|---:|---|
| GET | /produto?page=0&size=20 | 200 | Lista produtos paginados; tamanho máximo 100 |
| GET | /produto/{id} | 200 | Consulta produto por ID |
| POST | /produto | 201 | Cria produto e retorna o cabeçalho Location |
| PUT | /produto/{id} | 200 | Atualiza produto existente |
| DELETE | /produto/{id} | 204 | Exclui produto sem corpo de resposta |

A listagem é ordenada por nome em ordem crescente. O tamanho padrão é 20 registros por página. O parâmetro page deve ser não negativo; size deve estar entre 1 e 100.

Exemplo de criação:

    POST /produto
    Content-Type: application/json

    {
      "nome": "Notebook",
      "preco": 3500
    }

Erros inesperados retornam uma mensagem genérica e um identificador de correlação. Os detalhes técnicos permanecem nos logs do servidor.

## OpenAPI e monitoramento

- Swagger UI: /swagger-ui/index.html
- OpenAPI: /v3/api-docs
- Health check do Actuator: /actuator/health

Somente o endpoint health é exposto pelo Actuator, sem detalhes internos de saúde. Métricas e demais endpoints de gerenciamento não são publicados pela configuração padrão.

## Testes

Testes unitários e de controller:

    ./mvnw test

O teste ProdutoPostgresIntegrationTest utiliza Testcontainers e requer Docker disponível:

    ./mvnw -Dtest=ProdutoPostgresIntegrationTest test

A validação formal e as evidências dos testes serão registradas na Etapa 06 — Testes e Validação.

## Estrutura

A aplicação mantém separação entre controllers, serviços, repositórios, domínio, DTOs, mapeamento e tratamento global de exceções.
