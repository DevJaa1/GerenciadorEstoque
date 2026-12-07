package com.estoque.fornecedor.service;

import com.estoque.fornecedor.entity.Fornecedor;
import com.estoque.fornecedor.repository.FornecedorRepositorio;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FornecedorServiceTest {

    @Mock
    private FornecedorRepositorio fornecedorRepositorio;

    @InjectMocks
    private FornecedorService fornecedorService;

    @Test
    void deveSalvarFornecedorValidoERejeitarNomeVazio() {
        Fornecedor valido = new Fornecedor("Distribuidora X", "11999990000");
        valido.setEnderecoFornecedor("Rua Central, 100");

        when(fornecedorRepositorio.save(any(Fornecedor.class))).thenAnswer(inv -> inv.getArgument(0));

        Fornecedor salvo = fornecedorService.saveSupplier(valido);
        assertEquals("Distribuidora X", salvo.getNome());

        Fornecedor invalido = new Fornecedor("", "11999990000");
        invalido.setEnderecoFornecedor("Rua Central");
        assertThrows(IllegalArgumentException.class, () -> fornecedorService.saveSupplier(invalido));
    }

    @Test
    void deveLancarNotFoundQuandoFornecedorInexistente() {
        when(fornecedorRepositorio.findById(99L)).thenReturn(Optional.empty());
        assertThrows(EntityNotFoundException.class, () -> fornecedorService.findByIdSup(99L));
    }
}
