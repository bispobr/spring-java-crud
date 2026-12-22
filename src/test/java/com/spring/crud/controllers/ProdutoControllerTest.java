package com.spring.crud.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spring.crud.dto.RequisicaoProdutoDto;
import com.spring.crud.dto.RespostaProdutoDto;
import com.spring.crud.service.ProdutoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ProdutoControllerTest {

    @Mock
    private ProdutoService service;

    @InjectMocks
    private ProdutoController controller;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void listarProdutos_deveRetornarPagina() throws Exception {
        var produtos = List.of(
                new RespostaProdutoDto("1", "caneta", 10),
                new RespostaProdutoDto("2", "lapis", 20));
        when(service.listarProdutos(any(Pageable.class)))
                .thenReturn(new PageImpl<>(produtos, PageRequest.of(0, 20), 2));

        mockMvc.perform(get("/produto"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.size").value(20));

        verify(service).listarProdutos(any(Pageable.class));
    }

    @Test
    void listarProdutoExistente_deveRetornarProduto() throws Exception {
        var produto = new RespostaProdutoDto("1", "lapis", 10);
        when(service.listarPorId("1")).thenReturn(ResponseEntity.ok(produto));

        mockMvc.perform(get("/produto/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.nome").value("lapis"))
                .andExpect(jsonPath("$.preco").value(10));
    }

    @Test
    void listarProdutoInexistente_deveRetornar404() throws Exception {
        when(service.listarPorId("404")).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(get("/produto/404")).andExpect(status().isNotFound());
    }

    @Test
    void cadastrarProduto_deveRetornar201ELocation() throws Exception {
        var data = new RequisicaoProdutoDto("caneta", 10);
        when(service.cadastrarProduto(data)).thenReturn("produto-1");

        mockMvc.perform(post("/produto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/produto/produto-1"));

        verify(service).cadastrarProduto(data);
    }

    @Test
    void atualizarProduto_deveRetornarProdutoAtualizado() throws Exception {
        var data = new RequisicaoProdutoDto("caneta", 30);
        var resposta = new RespostaProdutoDto("2", "caneta", 30);
        when(service.atualizarProduto("2", data)).thenReturn(ResponseEntity.ok(resposta));

        mockMvc.perform(put("/produto/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(data)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("2"))
                .andExpect(jsonPath("$.preco").value(30));
    }

    @Test
    void deletarProdutoExistente_deveRetornar204() throws Exception {
        when(service.removerProduto("200")).thenReturn(ResponseEntity.noContent().build());
        mockMvc.perform(delete("/produto/200")).andExpect(status().isNoContent());
    }

    @Test
    void deletarProdutoInexistente_deveRetornar404() throws Exception {
        when(service.removerProduto("404")).thenReturn(ResponseEntity.notFound().build());
        mockMvc.perform(delete("/produto/404")).andExpect(status().isNotFound());
    }
}
