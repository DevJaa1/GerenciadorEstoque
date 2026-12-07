package com.estoque.produto.service;

import com.estoque.produto.entity.Categoria;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface InterfaceCategoria {

    Categoria saveCategory(Categoria cat);

    Page<Categoria> listAllCategory(Pageable pageable);

    Categoria findIdCategory(Long id);

    Categoria updateCategory(Long id, Categoria catup);

    void deleteCategoryId(Long id);
}
