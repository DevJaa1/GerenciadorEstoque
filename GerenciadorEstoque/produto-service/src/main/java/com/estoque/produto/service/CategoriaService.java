package com.estoque.produto.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.estoque.produto.entity.Categoria;
import com.estoque.produto.entity.Produto;
import com.estoque.produto.repository.CategoriaRepositorio;
import com.estoque.produto.repository.ProdutoRepositorio;

import jakarta.transaction.Transactional;

@Service
public class CategoriaService implements InterfaceCategoria {

    private final CategoriaRepositorio categoriaRepositorio;
    private final ProdutoRepositorio produtoRepositorio;

    public CategoriaService(CategoriaRepositorio categoriaRepositorio, ProdutoRepositorio produtoRepositorio) {
        this.categoriaRepositorio = categoriaRepositorio;
        this.produtoRepositorio = produtoRepositorio;
    }

    @Override
    public Categoria saveCategory(Categoria cat) {
        if (cat.getNomeCategoria() == null || cat.getNomeCategoria().isBlank()) {
            throw new RuntimeException("The category name is mandatory!");
        }
        return categoriaRepositorio.save(cat);
    }

    @Override
    public Page<Categoria> listAllCategory(Pageable pageable) {
        return categoriaRepositorio.findAll(pageable);
    }

    @Override
    public Categoria findIdCategory(Long id) {
        return categoriaRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Not Found"));
    }

    @Override
    @Transactional
    public Categoria updateCategory(Long id, Categoria catup) {
        Categoria catAtt = findIdCategory(id);
        catAtt.setNomeCategoria(catup.getNomeCategoria());
        catAtt.setDescricao(catup.getDescricao());
        return categoriaRepositorio.save(catAtt);
    }

    @Override
    @Transactional
    public void deleteCategoryId(Long id) {
        Categoria catDel = findIdCategory(id);

        List<Produto> produtosVinculados = produtoRepositorio.findByCategoriaId(id);
        for (Produto p : produtosVinculados) {
            p.setCategoria(null);
        }
        produtoRepositorio.saveAllAndFlush(produtosVinculados);

        categoriaRepositorio.delete(catDel);
    }
}
