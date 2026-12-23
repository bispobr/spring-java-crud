package com.spring.crud.config;

import com.spring.crud.domain.Produto;
import com.spring.crud.repository.ProdutoRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Component
@Profile("demo & !prod & !production")
public class CargaDemonstrativa implements CommandLineRunner {

    private static final List<Produto> PRODUTOS_DEMONSTRATIVOS = List.of(
            new Produto(null, "Notebook", 3500),
            new Produto(null, "Mouse sem fio", 120),
            new Produto(null, "Teclado mecânico", 280),
            new Produto(null, "Monitor 24 polegadas", 899),
            new Produto(null, "Headset USB", 210)
    );

    private final ProdutoRepository repository;

    public CargaDemonstrativa(ProdutoRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<Produto> produtosPendentes = PRODUTOS_DEMONSTRATIVOS.stream()
                .filter(produto -> !repository.existsByNome(produto.getNome()))
                .toList();

        if (produtosPendentes.isEmpty()) {
            log.info("Carga demonstrativa ignorada: os produtos já estão cadastrados");
            return;
        }

        repository.saveAll(produtosPendentes);
        log.info("Carga demonstrativa concluída: {} produto(s) inserido(s)",
                produtosPendentes.size());
    }
}
