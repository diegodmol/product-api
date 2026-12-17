package com.example.product.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "ESTOQUE")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EstoqueEntity {

    @EmbeddedId
    private EstoquePK id;

    @Column(name = "SALDO_INICIAL", precision = 15, scale = 2)
    private BigDecimal saldoInicial;

    @Column(name = "ENTRADA", precision = 15, scale = 2)
    private BigDecimal entrada;

    @Column(name = "SAIDA_ESTOQUE", precision = 15, scale = 2)
    private BigDecimal saidaEstoque;

    @Column(name = "VAL_SAIDA_VENDA", precision = 15, scale = 2)
    private BigDecimal valSaidaVenda;
}
