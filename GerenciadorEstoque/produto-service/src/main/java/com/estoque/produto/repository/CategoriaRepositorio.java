package com.estoque.produto.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.estoque.produto.entity.Categoria;
public interface CategoriaRepositorio extends JpaRepository<Categoria, Long> {
}
