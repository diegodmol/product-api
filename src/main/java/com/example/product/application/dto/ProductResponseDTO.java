package com.example.product.application.dto;

import java.math.BigDecimal;

public record ProductResponseDTO(
        Integer idSequencial,
        String idProduto,
        String descricao,
        BigDecimal precoCusto,
        BigDecimal venda,
        String ativo,
        BigDecimal saldo,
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
