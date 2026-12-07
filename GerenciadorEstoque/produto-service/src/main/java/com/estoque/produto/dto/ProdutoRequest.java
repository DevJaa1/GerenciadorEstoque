package com.estoque.produto.dto;

import java.math.BigDecimal;

public record ProdutoRequest(
        String nomeProduto,
        String descricao,
        Integer quantidadeItens,
        Boolean ativo,
        BigDecimal precoVenda,
        BigDecimal precoCusto,
        Long fornecedorId,
        FornecedorRef fornecedor
) {
    public record FornecedorRef(Long id) {
    }

    public Long resolveFornecedorId() {
        if (fornecedorId != null) {
            return fornecedorId;
        }
        return fornecedor != null ? fornecedor.id() : null;
    }
}
