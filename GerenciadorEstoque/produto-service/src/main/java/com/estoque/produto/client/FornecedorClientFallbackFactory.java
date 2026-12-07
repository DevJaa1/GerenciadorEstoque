package com.estoque.produto.client;

import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class FornecedorClientFallbackFactory implements FallbackFactory<FornecedorClient> {

    @Override
    public FornecedorClient create(Throwable cause) {
        return id -> {
            if (cause instanceof FeignException.NotFound) {
                throw new RuntimeException("Supplier Not Found");
            }
            throw new RuntimeException("Serviço de fornecedores temporariamente indisponível. Tente novamente.");
        };
    }
}
