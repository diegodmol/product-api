package com.example.product.repository;

import com.example.product.domain.entity.Product;
import com.example.product.infrastructure.persistence.adapter.EstoqueRepositoryAdapter;
import com.example.product.infrastructure.persistence.adapter.ProductRepositoryAdapter;
import com.example.product.infrastructure.persistence.entity.EstoqueEntity;
import com.example.product.infrastructure.persistence.entity.EstoquePK;
import com.example.product.infrastructure.persistence.entity.ProductEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Roda em H2. A busca por descrição usa sintaxe exclusiva do Firebird (FIRST/CONTAINING)
 * e por isso não é coberta aqui.
 */
@DataJpaTest
@ActiveProfiles("test")
@Import({EstoqueRepositoryAdapter.class, ProductRepositoryAdapter.class})
@DisplayName("Adapters de persistência - H2")
class PersistenceAdaptersTest {

    private static final LocalDateTime JAN = LocalDateTime.of(2026, 1, 1, 0, 0);
    private static final LocalDateTime FEV = LocalDateTime.of(2026, 2, 1, 0, 0);

    @Autowired private TestEntityManager em;
    @Autowired private EstoqueRepositoryAdapter estoqueAdapter;
    @Autowired private ProductRepositoryAdapter productAdapter;

    @Test
    @DisplayName("saldo usa apenas o último período de cada produto")
    void shouldUseLatestPeriod() {
        estoque("111", JAN, "100", "0", "0", "0");
        estoque("111", FEV, "10", "5", "2", "1");

        assertThat(estoqueAdapter.calcularSaldos(List.of("111")))
                .hasEntrySatisfying("111", s -> assertThat(s).isEqualByComparingTo("12"));
    }

    @Test
    @DisplayName("colunas NULL não zeram o saldo")
    void nullColumnsShouldBeTreatedAsZero() {
        estoque("111", FEV, "10", null, "3", null);

        assertThat(estoqueAdapter.calcularSaldos(List.of("111")))
                .hasEntrySatisfying("111", s -> assertThat(s).isEqualByComparingTo("7"));
    }

    @Test
    @DisplayName("saldo fracionado é truncado e produto sem estoque fica fora do mapa")
    void shouldTruncateAndIgnoreMissing() {
        estoque("111", FEV, "7.90", null, null, null);

        Map<String, BigDecimal> saldos = estoqueAdapter.calcularSaldos(List.of("111", "999"));

        assertThat(saldos).containsOnlyKeys("111");
        assertThat(saldos.get("111")).isEqualByComparingTo("7");
    }

    @Test
    @DisplayName("lista vazia de ids não consulta o banco")
    void emptyIdsShouldReturnEmptyMap() {
        assertThat(estoqueAdapter.calcularSaldos(List.of())).isEmpty();
    }

    @Test
    @DisplayName("findAll pagina e ordena por descrição, ignorando a ordenação do cliente")
    void findAllShouldPageAndSort() {
        produto(1, "333", "Caneta");
        produto(2, "111", "Borracha");
        produto(3, "222", "Apontador");

        Page<Product> page = productAdapter.findAll(PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "idProduto")));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).extracting(Product::descricao).containsExactly("Apontador", "Borracha");
    }

    private void estoque(String id, LocalDateTime periodo, String inicial, String entrada, String saida, String saidaVenda) {
        em.persist(new EstoqueEntity(new EstoquePK(id, periodo), bd(inicial), bd(entrada), bd(saida), bd(saidaVenda)));
        em.flush();
    }

    private void produto(int seq, String id, String descricao) {
        em.persist(new ProductEntity(seq, id, descricao, BigDecimal.ONE, BigDecimal.TEN, "S",
                null, null, null, null, null, null, null, null, null, null, null, null));
        em.flush();
    }

    private static BigDecimal bd(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
