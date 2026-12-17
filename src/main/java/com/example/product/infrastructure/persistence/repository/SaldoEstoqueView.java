package com.example.product.infrastructure.persistence.repository;

import java.math.BigDecimal;

/** Projeção do saldo de estoque por produto (consulta nativa). */
public interface SaldoEstoqueView {
    String getIdProduto();
    BigDecimal getSaldo();
}
