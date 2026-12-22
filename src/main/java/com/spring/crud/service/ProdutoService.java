package com.spring.crud.service;

import com.spring.crud.domain.Produto;
import com.spring.crud.dto.RequisicaoProdutoDto;
import com.spring.crud.dto.RespostaProdutoDto;
import com.spring.crud.mapper.ProdutoMapper;
import com.spring.crud.repository.ProdutoRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class ProdutoService {

    private final ProdutoRepository repository;
    private final ProdutoMapper mapper;

    public ProdutoService(ProdutoRepository repository, ProdutoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public Page<RespostaProdutoDto> listarProdutos(Pageable pageable) {
        log.info("Listagem paginada de produtos solicitada");
        return repository.findAll(pageable).map(mapper::paraRespostaProdutoDto);
    }

    @Cacheable(value = "produto", key = "#id")
    public ResponseEntity<RespostaProdutoDto> listarPorId(String id) {
        Optional<Produto> produtoEncontrado = repository.findById(id);
        return produtoEncontrado
                .map(produto -> ResponseEntity.ok(mapper.paraRespostaProdutoDto(produto)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Transactional
    public String cadastrarProduto(RequisicaoProdutoDto data) {
        Produto produto = mapper.paraProduto(data);
        Produto salvo = repository.save(produto);
        log.info("Novo produto cadastrado com sucesso");
        return salvo.getId();
    }

    @Transactional
    @CachePut(value = "produto", key = "#id")
    public ResponseEntity<RespostaProdutoDto> atualizarProduto(String id, RequisicaoProdutoDto data) {
        Optional<Produto> optionalProduto = repository.findById(id);
        if (optionalProduto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Produto produto = optionalProduto.get();
        produto.setNome(data.nome());
        produto.setPreco(data.preco());
        log.info("Produto atualizado com sucesso");
        return ResponseEntity.ok(mapper.paraRespostaProdutoDto(produto));
    }

    @Transactional
    @CacheEvict(value = "produto", key = "#id")
    public ResponseEntity<Void> removerProduto(String id) {
        if (repository.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        log.info("Produto removido com sucesso");
        return ResponseEntity.noContent().build();
    }
}
