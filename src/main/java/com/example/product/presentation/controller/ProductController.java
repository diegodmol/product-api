package com.example.product.presentation.controller;

import com.example.product.application.dto.ProductResponseDTO;
import com.example.product.application.usecase.ProductService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/produtos")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/v1/produtos?descricao=xxx — até 20 produtos ativos; lista vazia se nada for encontrado. */
    @GetMapping(params = "descricao")
    public List<ProductResponseDTO> findByDescricao(
            @RequestParam @NotBlank @Size(min = 3, max = 70) String descricao) {
        return productService.findByDescricao(descricao);
    }

    /** GET /api/v1/produtos?page=0&size=20 — listagem paginada (máx. 100 por página). */
    @GetMapping
    public PagedModel<ProductResponseDTO> findAll(Pageable pageable) {
        return new PagedModel<>(productService.findAll(pageable));
    }
}
