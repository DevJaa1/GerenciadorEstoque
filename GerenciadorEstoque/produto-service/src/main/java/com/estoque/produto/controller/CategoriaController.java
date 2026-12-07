package com.estoque.produto.controller;

import com.estoque.produto.entity.Categoria;
import com.estoque.produto.service.CategoriaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService catService;

    public CategoriaController(CategoriaService catService) {
        this.catService = catService;
    }

    @GetMapping
    public ResponseEntity<Page<Categoria>> listAllCat(Pageable pageable) {
        return ResponseEntity.ok(catService.listAllCategory(pageable));
    }

    @PostMapping
    public ResponseEntity<Categoria> creatCat(@RequestBody Categoria catNew) {
        Categoria cat = catService.saveCategory(catNew);
        return ResponseEntity.status(201).body(cat);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Categoria> catById(@PathVariable Long id) {
        return ResponseEntity.ok(catService.findIdCategory(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> attCat(
            @RequestBody Categoria catAtt,
            @PathVariable Long id) {
        return ResponseEntity.ok(catService.updateCategory(id, catAtt));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delCat(@PathVariable Long id) {
        catService.deleteCategoryId(id);
        return ResponseEntity.noContent().build();
    }
}
