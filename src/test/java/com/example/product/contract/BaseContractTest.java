package com.example.product.contract;

import com.example.product.application.usecase.ProductService;
import com.example.product.infrastructure.config.SecurityConfig;
import com.example.product.presentation.controller.ProductController;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static com.example.product.ProductFixtures.dto;
import static org.mockito.Mockito.when;

@WebMvcTest(controllers = ProductController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
public abstract class BaseContractTest {

    @Autowired private MockMvc mockMvc;
    @MockitoBean private ProductService productService;

    @BeforeEach
    void setup() {
        RestAssuredMockMvc.mockMvc(mockMvc);

        when(productService.findByDescricao("Descol"))
                .thenReturn(List.of(dto("1234567890123", "Descol", new BigDecimal("15"))));
        when(productService.findByDescricao("XPTO")).thenReturn(List.of());
    }
}
