package com.estoque.movimentacao.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

@Component
public class ProdutoClientFallbackFactory implements FallbackFactory<ProdutoClient> {

    private final ObjectMapper objectMapper;

    public ProdutoClientFallbackFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ProdutoClient create(Throwable cause) {
        return (id, tipo, quantidade) -> {
            if (cause instanceof FeignException feignEx && feignEx.status() >= 400 && feignEx.status() < 500) {
                String body = feignEx.contentUTF8();
                if (body != null && !body.isBlank()) {
                    try {
                        JsonNode node = objectMapper.readTree(body);
                        if (node.hasNonNull("message")) {
                            throw new RuntimeException(node.get("message").asText());
                        }
                    } catch (RuntimeException re) {
                        throw re;
                    } catch (Exception ignored) {
                        // fallback below
                    }
                }
            }
            throw new RuntimeException("Serviço de produtos temporariamente indisponível. Tente novamente.");
        };
    }
}
