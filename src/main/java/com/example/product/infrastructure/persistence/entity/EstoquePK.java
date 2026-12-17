package com.example.product.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Embeddable
@Getter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class EstoquePK implements Serializable {

    @Column(name = "ID_PRODUTO", length = 13)
    private String idProduto;

    @Column(name = "PERIODO")
    private LocalDateTime periodo;
}
