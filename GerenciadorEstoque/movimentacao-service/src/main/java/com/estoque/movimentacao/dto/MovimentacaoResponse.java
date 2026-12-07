package com.estoque.movimentacao.dto;

import com.estoque.movimentacao.entity.MovimentacaoEstoque;
import com.estoque.movimentacao.entity.TipoMovimentacao;

import java.time.LocalDateTime;

public record MovimentacaoResponse(
        Long id,
        ProdutoSummaryDTO produto,
        TipoMovimentacao tipo,
        Integer quantidade,
        LocalDateTime dataHora,
        String motivo
) {
    public record ProdutoSummaryDTO(Long id, String nomeProduto) {
    }

    public static MovimentacaoResponse from(MovimentacaoEstoque mov) {
        return new MovimentacaoResponse(
                mov.getId(),
                new ProdutoSummaryDTO(mov.getProdutoId(), mov.getNomeProduto()),
                mov.getTipo(),
                mov.getQuantidade(),
                mov.getDataHora(),
                mov.getMotivo()
        );
    }
}
