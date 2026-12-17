package com.example.product.application.mapper;

import com.example.product.application.dto.ProductResponseDTO;
import com.example.product.domain.entity.Product;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ProductMapper {

    public ProductResponseDTO toResponse(Product p, BigDecimal saldo) {
        return new ProductResponseDTO(
                p.idSequencial(),
                p.idProduto(),
                p.descricao(),
                p.precoCusto(),
                p.venda(),
                p.ativo(),
                saldo,
                p.venda01(),
                p.venda02(),
                p.venda03(),
                p.venda04(),
                p.venda05(),
                p.venda06(),
                p.venda07(),
                p.venda08(),
                p.venda09(),
                p.venda10(),
                p.venda11(),
                p.venda12()
        );
    }
}
