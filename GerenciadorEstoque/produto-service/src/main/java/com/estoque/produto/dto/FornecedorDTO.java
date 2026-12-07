package com.estoque.produto.dto;

public record FornecedorDTO(
        Long id,
        String nome,
        String numeroTelefone,
        String enderecoFornecedor
) {
}
