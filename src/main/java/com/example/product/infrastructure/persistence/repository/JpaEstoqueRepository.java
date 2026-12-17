package com.example.product.infrastructure.persistence.repository;

import com.example.product.infrastructure.persistence.entity.EstoqueEntity;
import com.example.product.infrastructure.persistence.entity.EstoquePK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface JpaEstoqueRepository extends JpaRepository<EstoqueEntity, EstoquePK> {

    /*
     * Saldo do último período de cada produto. COALESCE evita que um único
     * campo NULL anule o cálculo inteiro.
     */
    @Query(value = """
            SELECT e.ID_PRODUTO AS "idProduto",
                   COALESCE(e.SALDO_INICIAL, 0) + COALESCE(e.ENTRADA, 0)
                 - COALESCE(e.SAIDA_ESTOQUE, 0) - COALESCE(e.VAL_SAIDA_VENDA, 0) AS "saldo"
            FROM ESTOQUE e
            JOIN (
                SELECT ID_PRODUTO, MAX(PERIODO) AS ULTIMO_PERIODO
                FROM ESTOQUE
                WHERE ID_PRODUTO IN (:idsProduto)
                GROUP BY ID_PRODUTO
            ) ult ON e.ID_PRODUTO = ult.ID_PRODUTO
                 AND e.PERIODO = ult.ULTIMO_PERIODO
            """, nativeQuery = true)
    List<SaldoEstoqueView> calcularSaldosPorProdutos(@Param("idsProduto") Collection<String> idsProduto);
}
