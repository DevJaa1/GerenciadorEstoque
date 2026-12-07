package com.estoque.produto.controller;

import com.estoque.produto.dto.CategoriaDTO;
import com.estoque.produto.dto.FornecedorDTO;
import com.estoque.produto.dto.ProdutoResponse;
import com.estoque.produto.service.ProdutoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = ProdutoController.class)
class ProdutoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProdutoService produtoService;

    @Test
    void deveListarProdutosEAtualizarEstoque() throws Exception {
        ProdutoResponse prod = new ProdutoResponse(
                1L,
                "Mouse Gamer",
                "RGB",
                15,
                true,
                new BigDecimal("150.00"),
                new BigDecimal("80.00"),
                new CategoriaDTO(1L, "Periféricos", "TI"),
                new FornecedorDTO(2L, "TechDist", null, null)
        );

        when(produtoService.findAllproduct()).thenReturn(List.of(prod));
        when(produtoService.atualizarEstoque(1L, "ENTRADA", 5)).thenReturn(
                new ProdutoResponse(
                        1L, "Mouse Gamer", "RGB", 20, true,
                        new BigDecimal("150.00"), new BigDecimal("80.00"),
                        prod.categoria(), prod.fornecedor()
                )
        );

        mockMvc.perform(get("/produtos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomeProduto").value("Mouse Gamer"));

        mockMvc.perform(post("/produtos/1/estoque")
                        .param("tipo", "ENTRADA")
                        .param("quantidade", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantidadeItens").value(20));
    }
}
