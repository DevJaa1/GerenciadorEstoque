package com.estoque.movimentacao.repository;

import com.estoque.movimentacao.entity.MovimentacaoEstoque;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovimentacaoRepositorio extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque> findAllByOrderByDataHoraDesc();

    boolean existsByProdutoId(Long produtoId);
}
