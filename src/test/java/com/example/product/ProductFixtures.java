package com.example.product;

import com.example.product.application.dto.ProductResponseDTO;
import com.example.product.domain.entity.Product;

import java.math.BigDecimal;

public final class ProductFixtures {

    private ProductFixtures() {}

    /** Produto com vendas mensais distintas (1..12) para detectar campos trocados. */
    public static Product product(String idProduto, String descricao) {
        return new Product(1, idProduto, descricao, new BigDecimal("10.5000"), new BigDecimal("19.9900"), "S",
                bd(1), bd(2), bd(3), bd(4), bd(5), bd(6), bd(7), bd(8), bd(9), bd(10), bd(11), bd(12));
    }

    public static ProductResponseDTO dto(String idProduto, String descricao, BigDecimal saldo) {
        return new ProductResponseDTO(1, idProduto, descricao, new BigDecimal("10.5000"), new BigDecimal("19.9900"), "S",
                saldo, bd(1), bd(2), bd(3), bd(4), bd(5), bd(6), bd(7), bd(8), bd(9), bd(10), bd(11), bd(12));
    }

    private static BigDecimal bd(int value) {
        return BigDecimal.valueOf(value);
    }
}
