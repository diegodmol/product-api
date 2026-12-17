package com.example.product.web;

import com.example.product.application.usecase.ProductService;
import com.example.product.infrastructure.config.SecurityConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static com.example.product.ProductFixtures.dto;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = com.example.product.presentation.controller.ProductController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
@DisplayName("ProductController - Testes Web")
class ProductControllerTest {

    private static final String API_KEY = "X-API-Key";
    private static final String VALID_KEY = "test-api-key-0123456789abcdef0123456789";

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ProductService productService;

    @Nested
    @DisplayName("Segurança")
    class Seguranca {

        @Test
        @DisplayName("401 sem API key")
        void shouldRejectWithoutKey() throws Exception {
            mockMvc.perform(get("/api/v1/produtos").param("descricao", "Descol"))
                    .andExpect(status().isUnauthorized());
            verifyNoInteractions(productService);
        }

        @Test
        @DisplayName("401 com API key inválida")
        void shouldRejectInvalidKey() throws Exception {
            mockMvc.perform(get("/api/v1/produtos").param("descricao", "Descol").header(API_KEY, "errada"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("CORS libera apenas origens configuradas")
        void corsShouldAllowOnlyConfiguredOrigins() throws Exception {
            mockMvc.perform(options("/api/v1/produtos")
                            .header(HttpHeaders.ORIGIN, "http://localhost:3000")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                    .andExpect(status().isOk())
                    .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"));

            mockMvc.perform(options("/api/v1/produtos")
                            .header(HttpHeaders.ORIGIN, "https://malicioso.example")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested
    @DisplayName("GET /api/v1/produtos?descricao=")
    class BuscaPorDescricao {

        @Test
        @DisplayName("200 com produtos e saldo")
        void shouldReturn200() throws Exception {
            when(productService.findByDescricao("Descol"))
                    .thenReturn(List.of(dto("111", "Descol", new BigDecimal("42"))));

            mockMvc.perform(get("/api/v1/produtos").param("descricao", "Descol").header(API_KEY, VALID_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].descricao").value("Descol"))
                    .andExpect(jsonPath("$[0].saldo").value(42))
                    .andExpect(jsonPath("$[0].venda01").value(1))
                    .andExpect(jsonPath("$[0].venda12").value(12));
        }

        @Test
        @DisplayName("200 com lista vazia quando nada é encontrado")
        void shouldReturnEmptyList() throws Exception {
            when(productService.findByDescricao("XPTO")).thenReturn(List.of());

            mockMvc.perform(get("/api/v1/produtos").param("descricao", "XPTO").header(API_KEY, VALID_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("400 quando a descrição é curta demais")
        void shouldRejectShortDescricao() throws Exception {
            mockMvc.perform(get("/api/v1/produtos").param("descricao", "ab").header(API_KEY, VALID_KEY))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.status").value(400));
            verifyNoInteractions(productService);
        }
    }

    @Nested
    @DisplayName("GET /api/v1/produtos")
    class Listagem {

        @Test
        @DisplayName("200 com página de produtos")
        void shouldReturnPage() throws Exception {
            when(productService.findAll(any(Pageable.class))).thenReturn(
                    new PageImpl<>(List.of(dto("111", "Descol", BigDecimal.ONE)), PageRequest.of(0, 20), 1));

            mockMvc.perform(get("/api/v1/produtos").header(API_KEY, VALID_KEY))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].idProduto").value("111"))
                    .andExpect(jsonPath("$.page.totalElements").value(1));
        }
    }

    @Nested
    @DisplayName("Tratamento de erros")
    class Erros {

        @Test
        @DisplayName("rota inexistente retorna 404, não 500")
        void unknownRouteShouldReturn404() throws Exception {
            mockMvc.perform(get("/api/v1/nao-existe").header(API_KEY, VALID_KEY))
                    .andExpect(status().isNotFound());
        }

        @Test
        @DisplayName("erro inesperado retorna 500 com Problem Details sem detalhes internos")
        void unexpectedErrorShouldReturn500() throws Exception {
            when(productService.findByDescricao("Descol")).thenThrow(new IllegalStateException("detalhe interno"));

            mockMvc.perform(get("/api/v1/produtos").param("descricao", "Descol").header(API_KEY, VALID_KEY))
                    .andExpect(status().isInternalServerError())
                    .andExpect(jsonPath("$.title").value("Erro interno"))
                    .andExpect(jsonPath("$.detail").value("Ocorreu um erro inesperado."));
        }
    }
}
