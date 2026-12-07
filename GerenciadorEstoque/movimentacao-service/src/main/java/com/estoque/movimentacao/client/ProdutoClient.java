package com.estoque.movimentacao.client;

import com.estoque.movimentacao.dto.ProdutoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "produto-service", fallbackFactory = ProdutoClientFallbackFactory.class)
public interface ProdutoClient {

    @PostMapping("/produtos/{id}/estoque")
    ProdutoDTO atualizarEstoque(
            @PathVariable("id") Long id,
            @RequestParam("tipo") String tipo,
            @RequestParam("quantidade") int quantidade
    );
}
