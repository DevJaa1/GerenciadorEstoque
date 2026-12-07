package com.estoque.movimentacao.dto;

public record ProdutoDTO(
        Long id,
        String nomeProduto,
        Integer quantidadeItens,
        Boolean ativo
) {
}
