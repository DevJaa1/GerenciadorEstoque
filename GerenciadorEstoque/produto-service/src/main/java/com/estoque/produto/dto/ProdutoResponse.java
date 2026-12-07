package com.estoque.produto.dto;

import com.estoque.produto.entity.Produto;

import java.math.BigDecimal;

public record ProdutoResponse(
        Long id,
        String nomeProduto,
        String descricao,
        Integer quantidadeItens,
        Boolean ativo,
        BigDecimal precoVenda,
        BigDecimal precoCusto,
        CategoriaDTO categoria,
        FornecedorDTO fornecedor
) {
    public static ProdutoResponse from(Produto produto, FornecedorDTO fornecedorDTO) {
        CategoriaDTO catDto = produto.getCategoria() == null ? null : new CategoriaDTO(
                produto.getCategoria().getId(),
                produto.getCategoria().getNomeCategoria(),
                produto.getCategoria().getDescricao()
        );
        FornecedorDTO fornDto = fornecedorDTO != null
                ? fornecedorDTO
                : new FornecedorDTO(produto.getFornecedorId(), produto.getFornecedorNome(), null, null);

        return new ProdutoResponse(
                produto.getId(),
                produto.getNomeProduto(),
                produto.getDescricao(),
                produto.getQuantidadeItens(),
                produto.getAtivo(),
                produto.getPrecoVenda(),
                produto.getPrecoCusto(),
                catDto,
                fornDto
        );
    }
}
