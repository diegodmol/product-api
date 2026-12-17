package com.example.product.domain.port;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

public interface EstoqueRepository {

    /**
     * Saldo do último período de cada produto informado.
     * Produtos sem registro de estoque não aparecem no mapa.
     */
    Map<String, BigDecimal> calcularSaldos(Collection<String> idsProduto);
}
