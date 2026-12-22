package com.spring.crud.controllers;

import com.spring.crud.dto.RequisicaoProdutoDto;
import com.spring.crud.dto.RespostaProdutoDto;
import com.spring.crud.service.ProdutoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/produto")
public class ProdutoController {

    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    private final ProdutoService service;

    public ProdutoController(ProdutoService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(description = "Lista produtos de forma paginada e ordenada por nome.")
    @ApiResponse(responseCode = "200", description = "Listagem bem-sucedida")
    @ApiResponse(responseCode = "400", description = "Parâmetros de paginação inválidos")
    public ResponseEntity<Page<RespostaProdutoDto>> listarTodosProdutos(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "" + DEFAULT_PAGE_SIZE) @Min(1) @Max(MAX_PAGE_SIZE) int size) {
        log.info("Solicitação de listagem paginada de produtos recebida");
        return ResponseEntity.ok(service.listarProdutos(
                PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "nome"))));
    }

    @GetMapping("/{id}")
    @Operation(description = "Consulta produto por ID.")
    @ApiResponse(responseCode = "200", description = "Produto encontrado")
    @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    public ResponseEntity<RespostaProdutoDto> listarPorId(@PathVariable String id) {
        log.info("Solicitação de busca de produto por ID recebida");
        return service.listarPorId(id);
    }

    @PostMapping
    @Operation(description = "Cadastra um novo produto.")
    @ApiResponse(responseCode = "201", description = "Produto cadastrado com sucesso")
    @ApiResponse(responseCode = "400", description = "Dados enviados inválidos")
    public ResponseEntity<Void> cadastrarProduto(@RequestBody @Valid RequisicaoProdutoDto data) {
        log.info("Solicitação de cadastro de produto recebida");
        String id = service.cadastrarProduto(data);
        URI location = URI.create("/produto/" + id);
        return ResponseEntity.created(location).build();
    }

    @PutMapping("/{id}")
    @Operation(description = "Atualiza um produto existente.")
    @ApiResponse(responseCode = "200", description = "Produto atualizado com sucesso")
    @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    public ResponseEntity<RespostaProdutoDto> atualizarProduto(
            @PathVariable String id, @RequestBody @Valid RequisicaoProdutoDto data) {
        log.info("Solicitação de atualização de produto recebida");
        return service.atualizarProduto(id, data);
    }

    @DeleteMapping("/{id}")
    @Operation(description = "Remove um produto.")
    @ApiResponse(responseCode = "204", description = "Produto removido com sucesso")
    @ApiResponse(responseCode = "404", description = "Produto não encontrado")
    public ResponseEntity<Void> deletarProduto(@PathVariable String id) {
        log.info("Solicitação de remoção de produto recebida");
        return service.removerProduto(id);
    }
}
