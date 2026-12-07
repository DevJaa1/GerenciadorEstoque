package com.estoque.produto.service;

import com.estoque.produto.client.FornecedorClient;
import com.estoque.produto.dto.FornecedorDTO;
import com.estoque.produto.dto.ProdutoRequest;
import com.estoque.produto.dto.ProdutoResponse;
import com.estoque.produto.entity.Categoria;
import com.estoque.produto.entity.Produto;
import com.estoque.produto.repository.CategoriaRepositorio;
import com.estoque.produto.repository.ProdutoRepositorio;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceTest {

    @Mock
    private ProdutoRepositorio produtoRepo;

    @Mock
    private CategoriaRepositorio catRepo;

    @Mock
    private FornecedorClient fornecedorClient;

    @InjectMocks
    private ProdutoService produtoService;

    @Test
    void shouldRegisterProductValidatingFornecedorViaFeign() {
        Categoria cat = new Categoria("Periféricos", "Acessórios de TI");
        cat.setId(1L);
        FornecedorDTO forn = new FornecedorDTO(10L, "TechDist", "11999999999", "Rua A");
        ProdutoRequest req = new ProdutoRequest(
                "Mouse Gamer",
                "Mouse RGB",
                20,
                true,
                new BigDecimal("150.00"),
                new BigDecimal("80.00"),
                null,
                new ProdutoRequest.FornecedorRef(10L)
        );

        when(catRepo.findById(1L)).thenReturn(Optional.of(cat));
        when(fornecedorClient.buscarPorId(10L)).thenReturn(forn);
        when(produtoRepo.existsByNomeProdutoIgnoreCase("Mouse Gamer")).thenReturn(false);
        when(produtoRepo.save(any(Produto.class))).thenAnswer(inv -> {
            Produto p = inv.getArgument(0);
            p.setId(5L);
            return p;
        });

        ProdutoResponse response = produtoService.registerProduct(req, 1L);

        assertEquals(5L, response.id());
        assertEquals("TechDist", response.fornecedor().nome());
        assertEquals(20, response.quantidadeItens());
    }

    @Test
    void shouldUpdateStockOnEntryAndRejectInsufficientExit() {
        Produto prod = new Produto("Teclado", "Mecânico", 5, true, new BigDecimal("100"), new BigDecimal("200"));
        prod.setId(1L);

        when(produtoRepo.findById(1L)).thenReturn(Optional.of(prod));
        when(produtoRepo.saveAndFlush(any(Produto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProdutoResponse entrada = produtoService.atualizarEstoque(1L, "ENTRADA", 10);
        assertEquals(15, entrada.quantidadeItens());

        assertThrows(RuntimeException.class, () -> produtoService.atualizarEstoque(1L, "SAIDA", 50));
    }
}
