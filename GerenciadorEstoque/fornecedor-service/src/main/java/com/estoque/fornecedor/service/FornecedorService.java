package com.estoque.fornecedor.service;

import com.estoque.fornecedor.entity.Fornecedor;
import com.estoque.fornecedor.repository.FornecedorRepositorio;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FornecedorService implements InterfaceFornecedor {

    private final FornecedorRepositorio fornecedorRepositorio;

    public FornecedorService(FornecedorRepositorio fornecedorRepositorio) {
        this.fornecedorRepositorio = fornecedorRepositorio;
    }

    @Override
    public Fornecedor saveSupplier(Fornecedor sup) {
        if (sup.getNome() == null || sup.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome do fornecedor é obrigatório.");
        }
        if (sup.getNumeroTelefone() == null || sup.getNumeroTelefone().isBlank()) {
            throw new IllegalArgumentException("Telefone Inválido!");
        }
        if (sup.getEnderecoFornecedor() == null || sup.getEnderecoFornecedor().isBlank()) {
            throw new IllegalArgumentException("Endereço Inválido");
        }
        return fornecedorRepositorio.save(sup);
    }

    @Override
    public Page<Fornecedor> listAllFornecedor(Pageable pageable) {
        return fornecedorRepositorio.findAll(pageable);
    }

    @Override
    public Fornecedor findByIdSup(Long id) {
        return fornecedorRepositorio.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Supplier not found!"));
    }

    @Override
    public Fornecedor upSup(Long id, Fornecedor supAtt) {
        Fornecedor supExist = findByIdSup(id);
        supExist.setNumeroTelefone(supAtt.getNumeroTelefone());
        supExist.setNome(supAtt.getNome());
        supExist.setEnderecoFornecedor(supAtt.getEnderecoFornecedor());
        return fornecedorRepositorio.save(supExist);
    }

    @Override
    public void deleteSup(Long id) {
        findByIdSup(id);
        fornecedorRepositorio.deleteById(id);
    }
}
