package com.example.product.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "PRODUTO")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ProductEntity {

    @Id
    @Column(name = "ID_SEQUENCIAL")
    private Integer idSequencial;

    @Column(name = "ID_PRODUTO", length = 13, nullable = false)
    private String idProduto;

    @Column(name = "DESCRICAO", length = 70, nullable = false)
    private String descricao;

    @Column(name = "PRECO_CUSTO", precision = 15, scale = 4)
    private BigDecimal precoCusto;

    @Column(name = "VENDA", precision = 15, scale = 4)
    private BigDecimal venda;

    @Column(name = "ATIVO", length = 1)
    private String ativo;

    @Column(name = "VENDA_01", precision = 15, scale = 2)
    private BigDecimal venda01;

    @Column(name = "VENDA_02", precision = 15, scale = 2)
    private BigDecimal venda02;

    @Column(name = "VENDA_03", precision = 15, scale = 2)
    private BigDecimal venda03;

    @Column(name = "VENDA_04", precision = 15, scale = 2)
    private BigDecimal venda04;

    @Column(name = "VENDA_05", precision = 15, scale = 2)
    private BigDecimal venda05;

    @Column(name = "VENDA_06", precision = 15, scale = 2)
    private BigDecimal venda06;

    @Column(name = "VENDA_07", precision = 15, scale = 2)
    private BigDecimal venda07;

    @Column(name = "VENDA_08", precision = 15, scale = 2)
    private BigDecimal venda08;

    @Column(name = "VENDA_09", precision = 15, scale = 2)
    private BigDecimal venda09;

    @Column(name = "VENDA_10", precision = 15, scale = 2)
    private BigDecimal venda10;

    @Column(name = "VENDA_11", precision = 15, scale = 2)
    private BigDecimal venda11;

    @Column(name = "VENDA_12", precision = 15, scale = 2)
    private BigDecimal venda12;
}
