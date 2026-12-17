package com.example.product.domain.port;

import com.example.product.domain.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ProductRepository {

    /** Até 20 produtos ativos cuja descrição contém o texto informado (sem diferenciar maiúsculas). */
    List<Product> findAtivosByDescricao(String descricao);

    /** Página de produtos ordenada por descrição. */
    Page<Product> findAll(Pageable pageable);
}
