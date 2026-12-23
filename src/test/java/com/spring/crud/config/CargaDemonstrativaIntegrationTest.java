package com.spring.crud.config;

import com.spring.crud.domain.Produto;
import com.spring.crud.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles({"test", "demo"})
class CargaDemonstrativaIntegrationTest {

    @Autowired
    private ProdutoRepository repository;

    @Autowired
    private CargaDemonstrativa cargaDemonstrativa;

    @Test
    void deveCarregarCincoProdutosEManterQuantidadeAposNovaExecucao() {
        assertThat(repository.count()).isEqualTo(5);

        cargaDemonstrativa.run();

        assertThat(repository.count()).isEqualTo(5);
        assertThat(repository.findAll())
                .extracting(produto -> produto.getNome())
                .containsExactlyInAnyOrder(
                        "Notebook",
                        "Mouse sem fio",
                        "Teclado mecânico",
                        "Monitor 24 polegadas",
                        "Headset USB"
                );
    }

    @Test
    @Transactional
    void devePreservarProdutoPreexistenteSemSobrescreverSeusAtributos() {
        repository.deleteAll();
        Produto notebookExistente = repository.save(
                new Produto(null, "Notebook", 9876)
        );

        cargaDemonstrativa.run();

        Produto notebookPersistido = repository.findById(notebookExistente.getId())
                .orElseThrow();

        assertThat(repository.count()).isEqualTo(5);
        assertThat(notebookPersistido.getId()).isEqualTo(notebookExistente.getId());
        assertThat(notebookPersistido.getNome()).isEqualTo("Notebook");
        assertThat(notebookPersistido.getPreco()).isEqualTo(9876);
        assertThat(repository.findAll())
                .extracting(Produto::getNome)
                .containsExactlyInAnyOrder(
                        "Notebook",
                        "Mouse sem fio",
                        "Teclado mecânico",
                        "Monitor 24 polegadas",
                        "Headset USB"
                );
    }
}
