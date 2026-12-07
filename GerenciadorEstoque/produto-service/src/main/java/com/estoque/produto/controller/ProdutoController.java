package com.estoque.produto.controller;

import com.estoque.produto.dto.ProdutoRequest;
import com.estoque.produto.dto.ProdutoResponse;
import com.estoque.produto.service.ProdutoService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService prdService) {
        this.produtoService = prdService;
    }

    @GetMapping
    public ResponseEntity<List<ProdutoResponse>> listAll() {
        return ResponseEntity.ok(produtoService.findAllproduct());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProdutoResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(produtoService.productById(id));
    }

    @GetMapping("/categorias")
    public ResponseEntity<Page<ProdutoResponse>> findByCategory(
            @RequestParam String categoryname,
            Pageable pageable) {
        return ResponseEntity.ok(produtoService.listByCategory(categoryname, pageable));
    }

    @PostMapping("/categorias/{categoriaId}/produtos")
    public ResponseEntity<ProdutoResponse> saveProduct(
            @RequestBody ProdutoRequest produto,
            @PathVariable Long categoriaId) {
        ProdutoResponse prdNew = produtoService.registerProduct(produto, categoriaId);
        return ResponseEntity.status(HttpStatus.CREATED).body(prdNew);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProdutoResponse> attProduct(
            @RequestBody ProdutoRequest produto,
            @PathVariable Long id,
            @RequestParam(required = false) Long idCat) {
        return ResponseEntity.ok(produtoService.alterProduct(id, produto, idCat));
    }

    @PostMapping("/{id}/estoque")
    public ResponseEntity<ProdutoResponse> atualizarEstoque(
            @PathVariable Long id,
            @RequestParam String tipo,
            @RequestParam int quantidade) {
        return ResponseEntity.ok(produtoService.atualizarEstoque(id, tipo, quantidade));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable long id) {
        produtoService.deleteProductId(id);
        return ResponseEntity.noContent().build();
    }
}
