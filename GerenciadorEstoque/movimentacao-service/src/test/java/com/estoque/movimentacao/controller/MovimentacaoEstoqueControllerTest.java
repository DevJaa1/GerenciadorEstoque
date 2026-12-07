package com.estoque.movimentacao.controller;

import com.estoque.movimentacao.dto.MovimentacaoResponse;
import com.estoque.movimentacao.entity.TipoMovimentacao;
import com.estoque.movimentacao.service.MovimentacaoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = MovimentacaoEstoqueController.class)
class MovimentacaoEstoqueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MovimentacaoService movimentacaoService;

    @Test
    void deveRegistrarEListarMovimentacoes() throws Exception {
        MovimentacaoResponse resp = new MovimentacaoResponse(
                10L,
                new MovimentacaoResponse.ProdutoSummaryDTO(1L, "Teclado Mecânico"),
                TipoMovimentacao.ENTRADA,
                5,
                LocalDateTime.now(),
                "Reposição"
        );

        when(movimentacaoService.stockControl(1L, TipoMovimentacao.ENTRADA, 5, "Reposição")).thenReturn(resp);
        when(movimentacaoService.listAll()).thenReturn(List.of(resp));

        mockMvc.perform(post("/movimentacoes")
                        .param("idPrd", "1")
                        .param("tipo", "ENTRADA")
                        .param("quantidade", "5")
                        .param("description", "Reposição"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.produto.nomeProduto").value("Teclado Mecânico"));

        mockMvc.perform(get("/movimentacoes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("ENTRADA"));
    }
}
