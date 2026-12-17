package com.example.product.infrastructure.persistence.adapter;

import com.example.product.domain.port.EstoqueRepository;
import com.example.product.infrastructure.persistence.repository.JpaEstoqueRepository;
import com.example.product.infrastructure.persistence.repository.SaldoEstoqueView;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class EstoqueRepositoryAdapter implements EstoqueRepository {

    private final JpaEstoqueRepository jpaEstoqueRepository;

    public EstoqueRepositoryAdapter(JpaEstoqueRepository jpaEstoqueRepository) {
        this.jpaEstoqueRepository = jpaEstoqueRepository;
    }

    @Override
    public Map<String, BigDecimal> calcularSaldos(Collection<String> idsProduto) {
        if (idsProduto.isEmpty()) {
            return Map.of();
        }
        return jpaEstoqueRepository.calcularSaldosPorProdutos(idsProduto).stream()
                .collect(Collectors.toMap(
                        SaldoEstoqueView::getIdProduto,
                        // Regra herdada: saldo exibido como inteiro, truncando a parte fracionária.
                        v -> v.getSaldo().setScale(0, RoundingMode.DOWN)
                ));
    }
}
