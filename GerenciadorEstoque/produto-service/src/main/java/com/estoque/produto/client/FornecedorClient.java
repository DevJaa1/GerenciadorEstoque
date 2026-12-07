package com.estoque.produto.client;

import com.estoque.produto.dto.FornecedorDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "fornecedor-service", fallbackFactory = FornecedorClientFallbackFactory.class)
public interface FornecedorClient {

    @GetMapping("/fornecedores/{id}")
    FornecedorDTO buscarPorId(@PathVariable("id") Long id);
}
