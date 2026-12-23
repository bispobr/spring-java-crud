# API REST para Gerenciamento de Produtos

API REST para cadastro, consulta, atualização e exclusão de produtos, desenvolvida com Java 21 e Spring Boot.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-database-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Docker Compose](https://img.shields.io/badge/Docker%20Compose-supported-2496ED?logo=docker&logoColor=white)](https://docs.docker.com/compose/)

## Tecnologias

Java 21, Spring Boot 3.4.3, Spring Web, Spring Data JPA, Bean Validation, PostgreSQL, Flyway, Actuator, Springdoc OpenAPI, Maven, Docker Compose, JUnit, Mockito e Testcontainers.

## Requisitos

- JDK 21.
- Docker Engine e Docker Compose v2 para execução integrada e para o teste de integração com PostgreSQL via Testcontainers.
- Maven Wrapper incluído no repositório.

## Execução com Docker Compose

Crie a configuração local e substitua a senha de exemplo por uma senha forte:

    cp .env.example .env

O arquivo `.env` é ignorado pelo Git e não deve ser versionado.

Empacote e inicie os serviços:

    ./mvnw clean package
    docker compose up --build

O Compose aguarda o healthcheck do PostgreSQL antes de iniciar a aplicação. A API ficará disponível em http://localhost:8080.

Por padrão, a aplicação inicia sem inserir dados demonstrativos. Para habilitar explicitamente a carga fictícia no ambiente local:

    SPRING_PROFILES_ACTIVE=demo docker compose up --build

O perfil `demo` insere cinco produtos de exemplo. A carga consulta os nomes já cadastrados e insere somente os ausentes, evitando duplicações em inicializações posteriores. Ela não é ativada sem o perfil e é desabilitada quando `prod` ou `production` está ativo. Não habilite o perfil `demo` em ambientes de produção.

Para encerrar:

    docker compose down

Os dados permanecem no volume nomeado. Use `docker compose down -v` somente quando a remoção dos dados persistidos for intencional.

## Execução local

Configure as variáveis de ambiente:

- `DB_URL`: URL JDBC do PostgreSQL. Padrão: `jdbc:postgresql://localhost:5432/produto`.
- `DB_USERNAME`: usuário do banco. Padrão: `postgres`.
- `DB_PASSWORD`: senha do banco. Defina-a no ambiente; não a versione.

Execute normalmente, sem carga demonstrativa:

    ./mvnw spring-boot:run

Para iniciar com os cinco produtos fictícios de demonstração, habilite explicitamente o perfil `demo`:

    SPRING_PROFILES_ACTIVE=demo ./mvnw spring-boot:run

O schema é gerenciado pelas migrations do Flyway durante a inicialização.

## API

Base URL: http://localhost:8080

| Método | Endpoint | Sucesso | Outros resultados relevantes |
|---|---|---:|---|
| GET | `/produto?page=0&size=20` | 200 | 400 para parâmetros de paginação inválidos |
| GET | `/produto/{id}` | 200 | 404 quando o produto não existe |
| POST | `/produto` | 201 | 400 para dados inválidos; retorna o cabeçalho `Location` |
| PUT | `/produto/{id}` | 200 | 400 para dados inválidos; 404 quando o produto não existe |
| DELETE | `/produto/{id}` | 204 | 404 quando o produto não existe |

A listagem retorna uma página do Spring Data, ordenada por nome em ordem crescente. O parâmetro `page` começa em zero e não pode ser negativo. O tamanho padrão é 20 registros por página; `size` deve estar entre 1 e 100.

O corpo de criação e atualização utiliza os campos:

| Campo | Regra |
|---|---|
| `nome` | Obrigatório e não pode ser vazio ou conter somente espaços |
| `preco` | Obrigatório e deve ser informado como número inteiro |

Exemplo de criação:

    POST /produto
    Content-Type: application/json

    {
      "nome": "Notebook",
      "preco": 3500
    }

Erros de validação e JSON malformado retornam HTTP 400. Os erros de validação de campos apresentam um mapa com os campos inválidos; parâmetros inválidos ou JSON malformado retornam uma mensagem de erro. Recursos inexistentes retornam HTTP 404. Erros inesperados retornam HTTP 500 com mensagem genérica e identificador `correlationId`; os detalhes técnicos são registrados nos logs do servidor.

## OpenAPI e monitoramento

- Swagger UI: `/swagger-ui/index.html`
- OpenAPI: `/v3/api-docs`
- Health check do Actuator: `/actuator/health`

Somente o endpoint `health` é exposto pelo Actuator, sem detalhes internos de saúde. Métricas e demais endpoints de gerenciamento não são publicados pela configuração padrão.

## Testes

Execute a suíte Maven:

    ./mvnw test

A suíte inclui o teste `ProdutoPostgresIntegrationTest`, que utiliza Testcontainers com PostgreSQL real e requer Docker disponível. Para executar esse teste isoladamente:

    ./mvnw -Dtest=ProdutoPostgresIntegrationTest test

Na validação formal registrada para este repositório, `clean verify` concluiu com `BUILD SUCCESS` e 20 testes sem falhas, erros ou ignorados; Testcontainers foi explicitamente mantido fora do escopo executado. A validação complementar da carga demonstrativa executou separadamente 27 testes com H2 em memória, também sem falhas, erros ou ignorados. Essa execução complementar excluiu `ProdutoPostgresIntegrationTest`; portanto, também não representa validação do Testcontainers. A persistência PostgreSQL foi verificada separadamente por meio do Docker Compose, incluindo recuperação dos mesmos dados após reinicialização dos containers.

## Estrutura

A aplicação separa responsabilidades em:

- `controllers`: recebe requisições HTTP, aplica validações de parâmetros e define os códigos de resposta.
- `service`: implementa as operações de negócio e coordena o acesso aos dados.
- `repository`: abstrai a persistência por Spring Data JPA.
- `domain`: contém a entidade persistida `Produto`.
- `dto` e `mapper`: definem os dados de entrada/saída e sua conversão.
- `exception`: centraliza o tratamento das exceções HTTP.

O Flyway controla a evolução do schema do PostgreSQL por migrations versionadas. O perfil `demo` é opcional e destinado exclusivamente a dados fictícios de demonstração.
