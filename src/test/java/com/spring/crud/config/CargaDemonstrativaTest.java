package com.spring.crud.config;

import com.spring.crud.domain.Produto;
import com.spring.crud.repository.ProdutoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CargaDemonstrativaTest {

    @Mock
    private ProdutoRepository repository;

    @Test
    void deveInserirSomenteProdutosAusentesEPermitirReexecucaoSemDuplicar() {
        Set<String> nomesExistentes = new HashSet<>();
        nomesExistentes.add("Notebook");

        when(repository.existsByNome(anyString()))
                .thenAnswer(invocation -> nomesExistentes.contains(invocation.getArgument(0)));
        List<String> nomesEnviadosParaSaveAll = new ArrayList<>();
        when(repository.saveAll(anyIterable())).thenAnswer(invocation -> {
            Iterable<Produto> produtos = invocation.getArgument(0);
            List<Produto> salvos = new ArrayList<>();
            produtos.forEach(produto -> {
                nomesEnviadosParaSaveAll.add(produto.getNome());
                nomesExistentes.add(produto.getNome());
                salvos.add(produto);
            });
            return salvos;
        });

        CargaDemonstrativa carga = new CargaDemonstrativa(repository);

        carga.run();
        carga.run();

        verify(repository, times(10)).existsByNome(anyString());
        verify(repository, times(1)).saveAll(anyIterable());
        assertEquals(5, nomesExistentes.size());
        assertEquals(List.of(
                "Mouse sem fio",
                "Teclado mecânico",
                "Monitor 24 polegadas",
                "Headset USB"
        ), nomesEnviadosParaSaveAll);
        assertEquals(4, nomesEnviadosParaSaveAll.size());
    }
}
