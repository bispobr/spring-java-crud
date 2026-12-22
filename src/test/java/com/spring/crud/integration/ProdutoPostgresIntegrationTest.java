package com.spring.crud.integration;

import com.spring.crud.domain.Produto;
import com.spring.crud.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@SpringBootTest
class ProdutoPostgresIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES =
            new PostgreSQLContainer<>("postgres:15-alpine")
                    .withDatabaseName("produto")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private ProdutoRepository repository;

    @Test
    void deveExecutarMigrationEOperacoesCrudNoPostgresql() {
        Produto produto = new Produto(null, "Produto de integração", 125);
        Produto salvo = repository.saveAndFlush(produto);

        assertThat(salvo.getId()).isNotBlank();
        assertThat(repository.findById(salvo.getId()))
                .get()
                .extracting(Produto::getNome)
                .isEqualTo("Produto de integração");

        repository.deleteById(salvo.getId());
        assertThat(repository.findById(salvo.getId())).isEmpty();
    }
}
