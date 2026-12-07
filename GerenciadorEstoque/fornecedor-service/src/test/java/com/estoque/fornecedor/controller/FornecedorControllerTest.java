package com.estoque.fornecedor.controller;

import com.estoque.fornecedor.entity.Fornecedor;
import com.estoque.fornecedor.service.FornecedorService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FornecedorController.class)
class FornecedorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FornecedorService fornecedorService;

    @Test
    void deveCriarEBuscarFornecedor() throws Exception {
        Fornecedor forn = new Fornecedor("TechDist", "11999999999");
        forn.setEnderecoFornecedor("Av. Brasil, 50");

        when(fornecedorService.saveSupplier(any(Fornecedor.class))).thenReturn(forn);
        when(fornecedorService.findByIdSup(1L)).thenReturn(forn);

        mockMvc.perform(post("/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"TechDist\",\"numeroTelefone\":\"11999999999\",\"enderecoFornecedor\":\"Av. Brasil, 50\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("TechDist"));

        mockMvc.perform(get("/fornecedores/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("TechDist"));
    }

    @Test
    void deveRetornar404QuandoFornecedorNaoEncontrado() throws Exception {
        when(fornecedorService.findByIdSup(99L)).thenThrow(new EntityNotFoundException("Supplier not found!"));

        mockMvc.perform(get("/fornecedores/99"))
                .andExpect(status().isNotFound());
    }
}
