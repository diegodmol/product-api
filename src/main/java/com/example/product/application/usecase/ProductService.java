package com.example.product.application.usecase;

import com.example.product.application.dto.ProductResponseDTO;
import com.example.product.application.mapper.ProductMapper;
import com.example.product.domain.entity.Product;
import com.example.product.domain.port.EstoqueRepository;
import com.example.product.domain.port.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final EstoqueRepository estoqueRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository, EstoqueRepository estoqueRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.estoqueRepository = estoqueRepository;
        this.productMapper = productMapper;
    }

    public List<ProductResponseDTO> findByDescricao(String descricao) {
        List<Product> products = productRepository.findAtivosByDescricao(descricao.trim());
        if (products.isEmpty()) {
            return List.of();
        }
        Map<String, BigDecimal> saldos = saldosDe(products);
        return products.stream()
                .map(p -> toResponse(p, saldos))
                .toList();
    }

    public Page<ProductResponseDTO> findAll(Pageable pageable) {
        Page<Product> page = productRepository.findAll(pageable);
        Map<String, BigDecimal> saldos = saldosDe(page.getContent());
        return page.map(p -> toResponse(p, saldos));
    }

    private Map<String, BigDecimal> saldosDe(List<Product> products) {
        if (products.isEmpty()) {
            return Map.of();
        }
        List<String> ids = products.stream().map(Product::idProduto).distinct().toList();
        return estoqueRepository.calcularSaldos(ids);
    }

    private ProductResponseDTO toResponse(Product p, Map<String, BigDecimal> saldos) {
        return productMapper.toResponse(p, saldos.getOrDefault(p.idProduto(), BigDecimal.ZERO));
    }
}
