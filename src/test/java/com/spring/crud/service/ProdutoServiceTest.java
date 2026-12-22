package com.spring.crud.service;

import com.spring.crud.domain.Produto;
import com.spring.crud.dto.RequisicaoProdutoDto;
import com.spring.crud.dto.RespostaProdutoDto;
import com.spring.crud.mapper.ProdutoMapper;
import com.spring.crud.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepository repository;

    @Mock
    private ProdutoMapper mapper;

    @InjectMocks
    private ProdutoService service;

    private Produto produto;

    @BeforeEach
    void setup() {
        produto = new Produto("200", "Liquidificador", 200);
    }

    @Test
    void listarProdutos_deveRetornarPaginaMapeada() {
        var pageable = PageRequest.of(0, 20);
        var resposta = new RespostaProdutoDto("200", "Liquidificador", 200);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(produto), pageable, 1));
        when(mapper.paraRespostaProdutoDto(produto)).thenReturn(resposta);

        var resultado = service.listarProdutos(pageable);

        assertEquals(1, resultado.getTotalElements());
        assertEquals(resposta, resultado.getContent().getFirst());
        verify(repository).findAll(pageable);
    }

    @Test
    void listarPorId_produtoExistente_deveRetornar200() {
        var resposta = new RespostaProdutoDto("200", "Liquidificador", 200);
        when(repository.findById("200")).thenReturn(Optional.of(produto));
        when(mapper.paraRespostaProdutoDto(produto)).thenReturn(resposta);

        var resultado = service.listarPorId("200");

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertEquals(resposta, resultado.getBody());
    }

    @Test
    void listarPorId_produtoInexistente_deveRetornar404() {
        when(repository.findById("404")).thenReturn(Optional.empty());

        var resultado = service.listarPorId("404");

        assertEquals(HttpStatus.NOT_FOUND, resultado.getStatusCode());
        assertNull(resultado.getBody());
    }

    @Test
    void cadastrarProduto_devePersistirERetornarId() {
        var data = new RequisicaoProdutoDto("Geladeira", 1500);
        var novoProduto = new Produto("novo-id", "Geladeira", 1500);
        when(mapper.paraProduto(data)).thenReturn(novoProduto);
        when(repository.save(novoProduto)).thenReturn(novoProduto);

        String id = service.cadastrarProduto(data);

        assertEquals("novo-id", id);
        verify(repository).save(novoProduto);
    }

    @Test
    void atualizarProduto_produtoExistente_deveAtualizar() {
        var data = new RequisicaoProdutoDto("Geladeira", 1800);
        var resposta = new RespostaProdutoDto("200", "Geladeira", 1800);
        when(repository.findById("200")).thenReturn(Optional.of(produto));
        when(mapper.paraRespostaProdutoDto(produto)).thenReturn(resposta);

        var resultado = service.atualizarProduto("200", data);

        assertEquals(HttpStatus.OK, resultado.getStatusCode());
        assertEquals(resposta, resultado.getBody());
        assertEquals("Geladeira", produto.getNome());
        assertEquals(1800, produto.getPreco());
    }

    @Test
    void atualizarProduto_produtoInexistente_deveRetornar404() {
        when(repository.findById("404")).thenReturn(Optional.empty());

        var resultado = service.atualizarProduto("404", new RequisicaoProdutoDto("X", 1));

        assertEquals(HttpStatus.NOT_FOUND, resultado.getStatusCode());
        verifyNoInteractions(mapper);
    }

    @Test
    void removerProduto_produtoExistente_deveRetornar204() {
        when(repository.findById("200")).thenReturn(Optional.of(produto));

        var resultado = service.removerProduto("200");

        assertEquals(HttpStatus.NO_CONTENT, resultado.getStatusCode());
        verify(repository).deleteById("200");
    }

    @Test
    void removerProduto_produtoInexistente_deveRetornar404() {
        when(repository.findById("404")).thenReturn(Optional.empty());

        var resultado = service.removerProduto("404");

        assertEquals(HttpStatus.NOT_FOUND, resultado.getStatusCode());
        verify(repository, never()).deleteById(anyString());
    }
}
