package com.example.product.unit;

import com.example.product.application.dto.ProductResponseDTO;
import com.example.product.application.mapper.ProductMapper;
import com.example.product.application.usecase.ProductService;
import com.example.product.domain.entity.Product;
import com.example.product.domain.port.EstoqueRepository;
import com.example.product.domain.port.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static com.example.product.ProductFixtures.product;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService - Testes Unitários")
class ProductServiceTest {

    @Mock private ProductRepository productRepository;
    @Mock private EstoqueRepository estoqueRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository, estoqueRepository, new ProductMapper());
    }

    @Nested
    @DisplayName("findByDescricao")
    class FindByDescricao {

        @Test
        @DisplayName("combina produto e saldo sem trocar os campos de venda")
        void shouldMapSaldoAndVendas() {
            when(productRepository.findAtivosByDescricao("Descol")).thenReturn(List.of(product("111", "Descol")));
            when(estoqueRepository.calcularSaldos(List.of("111"))).thenReturn(Map.of("111", new BigDecimal("42")));

            List<ProductResponseDTO> result = productService.findByDescricao("  Descol ");

            assertThat(result).hasSize(1);
            ProductResponseDTO dto = result.get(0);
            assertThat(dto.saldo()).isEqualByComparingTo("42");
            assertThat(dto.venda01()).isEqualByComparingTo("1");
            assertThat(dto.venda12()).isEqualByComparingTo("12");
        }

        @Test
        @DisplayName("usa saldo zero para produto sem estoque")
        void shouldDefaultSaldoToZero() {
            when(productRepository.findAtivosByDescricao("Descol")).thenReturn(List.of(product("111", "Descol")));
            when(estoqueRepository.calcularSaldos(List.of("111"))).thenReturn(Map.of());

            assertThat(productService.findByDescricao("Descol").get(0).saldo()).isEqualByComparingTo("0");
        }

        @Test
        @DisplayName("retorna lista vazia sem consultar o estoque quando nada é encontrado")
        void shouldReturnEmptyList() {
            when(productRepository.findAtivosByDescricao("XPTO")).thenReturn(List.of());

            assertThat(productService.findByDescricao("XPTO")).isEmpty();
            verifyNoInteractions(estoqueRepository);
        }
    }

    @Nested
    @DisplayName("findAll")
    class FindAll {

        @Test
        @DisplayName("retorna a página com o saldo de cada produto")
        void shouldReturnPageWithSaldo() {
            PageRequest pageable = PageRequest.of(0, 2);
            Page<Product> page = new PageImpl<>(List.of(product("111", "A"), product("222", "B")), pageable, 5);
            when(productRepository.findAll(pageable)).thenReturn(page);
            when(estoqueRepository.calcularSaldos(List.of("111", "222"))).thenReturn(Map.of("111", BigDecimal.TEN));

            Page<ProductResponseDTO> result = productService.findAll(pageable);

            assertThat(result.getTotalElements()).isEqualTo(5);
            assertThat(result.getContent()).extracting(ProductResponseDTO::saldo)
                    .usingElementComparator(BigDecimal::compareTo)
                    .containsExactly(BigDecimal.TEN, BigDecimal.ZERO);
        }

        @Test
        @DisplayName("página vazia não consulta o estoque")
        void emptyPageShouldNotQueryEstoque() {
            PageRequest pageable = PageRequest.of(3, 20);
            when(productRepository.findAll(pageable)).thenReturn(Page.empty(pageable));

            assertThat(productService.findAll(pageable)).isEmpty();
            verifyNoInteractions(estoqueRepository);
        }
    }
}
