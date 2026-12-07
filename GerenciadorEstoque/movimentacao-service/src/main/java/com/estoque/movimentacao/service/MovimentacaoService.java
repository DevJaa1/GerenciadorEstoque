package com.estoque.movimentacao.service;

import com.estoque.movimentacao.client.ProdutoClient;
import com.estoque.movimentacao.dto.MovimentacaoResponse;
import com.estoque.movimentacao.dto.ProdutoDTO;
import com.estoque.movimentacao.entity.MovimentacaoEstoque;
import com.estoque.movimentacao.entity.TipoMovimentacao;
import com.estoque.movimentacao.repository.MovimentacaoRepositorio;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MovimentacaoService {

    private final MovimentacaoRepositorio movimentacaoRepositorio;
    private final ProdutoClient produtoClient;
    private final ObjectMapper objectMapper;

    public MovimentacaoService(
            MovimentacaoRepositorio movimentacaoRepositorio,
            ProdutoClient produtoClient,
            ObjectMapper objectMapper) {
        this.movimentacaoRepositorio = movimentacaoRepositorio;
        this.produtoClient = produtoClient;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public MovimentacaoResponse stockControl(Long idPrd, TipoMovimentacao tipo, int quantidade, String description) {
        ProdutoDTO produtoAtualizado;
        try {
            produtoAtualizado = produtoClient.atualizarEstoque(idPrd, tipo.name(), quantidade);
        } catch (FeignException ex) {
            throw new RuntimeException(extractFeignMessage(ex));
        }

        if (produtoAtualizado == null || produtoAtualizado.id() == null) {
            throw new RuntimeException("Produto não encontrado no produto-service");
        }

        MovimentacaoEstoque mov = new MovimentacaoEstoque();
        mov.setProdutoId(produtoAtualizado.id());
        mov.setNomeProduto(produtoAtualizado.nomeProduto());
        mov.setTipo(tipo);
        mov.setQuantidade(quantidade);
        mov.setMotivo(description);
        mov.setDataHora(LocalDateTime.now());

        MovimentacaoEstoque saved = movimentacaoRepositorio.saveAndFlush(mov);
        return MovimentacaoResponse.from(saved);
    }

    public List<MovimentacaoResponse> listAll() {
        return movimentacaoRepositorio.findAllByOrderByDataHoraDesc().stream()
                .map(MovimentacaoResponse::from)
                .toList();
    }

    private String extractFeignMessage(FeignException ex) {
        String body = ex.contentUTF8();
        if (body != null && !body.isBlank()) {
            try {
                JsonNode node = objectMapper.readTree(body);
                if (node.hasNonNull("message")) {
                    return node.get("message").asText();
                }
            } catch (Exception ignored) {
                // fallback to generic message below
            }
        }
        return "Erro ao atualizar estoque no produto-service: " + ex.getMessage();
    }
}
