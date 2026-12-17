package com.example.product.domain.entity;

import java.math.BigDecimal;

/**
 * Produto do domínio. O saldo de estoque não faz parte do produto:
 * é obtido separadamente (EstoqueRepository) e combinado na camada de aplicação.
 */
public record Product(
        Integer idSequencial,
        String idProduto,
        String descricao,
        BigDecimal precoCusto,
        BigDecimal venda,
        String ativo,
        BigDecimal venda01,
        BigDecimal venda02,
        BigDecimal venda03,
        BigDecimal venda04,
        BigDecimal venda05,
        BigDecimal venda06,
        BigDecimal venda07,
        BigDecimal venda08,
        BigDecimal venda09,
        BigDecimal venda10,
        BigDecimal venda11,
        BigDecimal venda12
) {}
