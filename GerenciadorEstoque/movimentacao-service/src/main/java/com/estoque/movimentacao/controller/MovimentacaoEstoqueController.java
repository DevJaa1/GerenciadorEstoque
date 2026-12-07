package com.estoque.movimentacao.controller;

import com.estoque.movimentacao.dto.MovimentacaoResponse;
import com.estoque.movimentacao.entity.TipoMovimentacao;
import com.estoque.movimentacao.service.MovimentacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/movimentacoes")
public class MovimentacaoEstoqueController {

    private final MovimentacaoService movimentacaoService;

    public MovimentacaoEstoqueController(MovimentacaoService movimentacaoService) {
        this.movimentacaoService = movimentacaoService;
    }

    @GetMapping
    public ResponseEntity<List<MovimentacaoResponse>> listAll() {
        return ResponseEntity.ok(movimentacaoService.listAll());
    }

    @PostMapping
    public ResponseEntity<MovimentacaoResponse> createStockMovement(
            @RequestParam Long idPrd,
            @RequestParam TipoMovimentacao tipo,
            @RequestParam int quantidade,
            @RequestParam String description) {
        MovimentacaoResponse novaMovimentacao = movimentacaoService.stockControl(
                idPrd,
                tipo,
                quantidade,
                description
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(novaMovimentacao);
    }
}
