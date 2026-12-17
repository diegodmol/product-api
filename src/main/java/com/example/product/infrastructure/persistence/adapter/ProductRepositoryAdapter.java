package com.example.product.infrastructure.persistence.adapter;

import com.example.product.domain.entity.Product;
import com.example.product.domain.port.ProductRepository;
import com.example.product.infrastructure.persistence.entity.ProductEntity;
import com.example.product.infrastructure.persistence.repository.JpaProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductRepositoryAdapter implements ProductRepository {

    private static final Sort ORDEM_PADRAO = Sort.by("descricao", "idSequencial");

    private final JpaProductRepository jpaRepository;

    public ProductRepositoryAdapter(JpaProductRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Product> findAtivosByDescricao(String descricao) {
        return jpaRepository.findAtivosByDescricao(descricao).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Page<Product> findAll(Pageable pageable) {
        // Ordenação fixa: o cliente escolhe apenas página e tamanho.
        Pageable ordenado = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), ORDEM_PADRAO);
        return jpaRepository.findAll(ordenado).map(this::toDomain);
    }

    private Product toDomain(ProductEntity e) {
        return new Product(
                e.getIdSequencial(),
                e.getIdProduto(),
                e.getDescricao(),
                e.getPrecoCusto(),
                e.getVenda(),
                e.getAtivo(),
                e.getVenda01(),
                e.getVenda02(),
                e.getVenda03(),
                e.getVenda04(),
                e.getVenda05(),
                e.getVenda06(),
                e.getVenda07(),
                e.getVenda08(),
                e.getVenda09(),
                e.getVenda10(),
                e.getVenda11(),
                e.getVenda12()
        );
    }
}
