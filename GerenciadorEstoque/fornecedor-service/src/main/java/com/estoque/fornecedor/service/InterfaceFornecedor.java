package com.estoque.fornecedor.service;

import com.estoque.fornecedor.entity.Fornecedor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InterfaceFornecedor {

    Fornecedor saveSupplier(Fornecedor sup);

    Page<Fornecedor> listAllFornecedor(Pageable pageable);

    Fornecedor findByIdSup(Long id);

    Fornecedor upSup(Long id, Fornecedor supAtt);

    void deleteSup(Long id);
}
