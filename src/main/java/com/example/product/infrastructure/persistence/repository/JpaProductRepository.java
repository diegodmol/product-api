package com.example.product.infrastructure.persistence.repository;

import com.example.product.infrastructure.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface JpaProductRepository extends JpaRepository<ProductEntity, Integer> {

    /*
     * CONTAINING é nativo do Firebird: busca por substring sem diferenciar maiúsculas
     * e não interpreta curingas (% e _), dispensando UPPER(...) LIKE '%x%'.
     */
    @Query(value = """
            SELECT FIRST 20 * FROM PRODUTO
            WHERE DESCRICAO CONTAINING :descricao
              AND ATIVO = 'S'
            ORDER BY DESCRICAO
            """, nativeQuery = true)
    List<ProductEntity> findAtivosByDescricao(@Param("descricao") String descricao);
}
