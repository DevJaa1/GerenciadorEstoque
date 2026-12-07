package com.estoque.movimentacao.service;

import com.estoque.movimentacao.client.ProdutoClient;
import com.estoque.movimentacao.dto.MovimentacaoResponse;
import com.estoque.movimentacao.dto.ProdutoDTO;
import com.estoque.movimentacao.entity.MovimentacaoEstoque;
import com.estoque.movimentacao.entity.TipoMovimentacao;
import com.estoque.movimentacao.repository.MovimentacaoRepositorio;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimentacaoServiceTest {

    @Mock
    private MovimentacaoRepositorio movimentacaoRepositorio;

    @Mock
    private ProdutoClient produtoClient;

    private MovimentacaoService movimentacaoService;

    @BeforeEach
    void setUp() {
        movimentacaoService = new MovimentacaoService(movimentacaoRepositorio, produtoClient, new ObjectMapper());
    }

    @Test
    void shouldRegisterMovementAfterUpdatingProductStockViaFeign() {
        when(produtoClient.atualizarEstoque(1L, "ENTRADA", 10))
                .thenReturn(new ProdutoDTO(1L, "Monitor 27\"", 30, true));
        when(movimentacaoRepositorio.saveAndFlush(any(MovimentacaoEstoque.class)))
                .thenAnswer(inv -> {
                    MovimentacaoEstoque m = inv.getArgument(0);
                    m.setId(99L);
                    return m;
                });

        MovimentacaoResponse response = movimentacaoService.stockControl(
                1L,
                TipoMovimentacao.ENTRADA,
                10,
                "Compra de reposição"
        );

        verify(produtoClient).atualizarEstoque(1L, "ENTRADA", 10);
        assertEquals(99L, response.id());
        assertEquals("Monitor 27\"", response.produto().nomeProduto());
        assertEquals(TipoMovimentacao.ENTRADA, response.tipo());
        assertEquals(10, response.quantidade());
    }
}
