package com.estoque.produto.service;

import com.estoque.produto.client.FornecedorClient;
import com.estoque.produto.dto.FornecedorDTO;
import com.estoque.produto.dto.ProdutoRequest;
import com.estoque.produto.dto.ProdutoResponse;
import com.estoque.produto.entity.Categoria;
import com.estoque.produto.entity.Produto;
import com.estoque.produto.repository.CategoriaRepositorio;
import com.estoque.produto.repository.ProdutoRepositorio;
import feign.FeignException;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProdutoService {

    private final ProdutoRepositorio produtoRepo;
    private final CategoriaRepositorio catRepo;
    private final FornecedorClient fornecedorClient;

    public ProdutoService(
            ProdutoRepositorio produtoRepo,
            CategoriaRepositorio catRepo,
            FornecedorClient fornecedorClient) {
        this.produtoRepo = produtoRepo;
        this.catRepo = catRepo;
        this.fornecedorClient = fornecedorClient;
    }

    public List<ProdutoResponse> findAllproduct() {
        return produtoRepo.findByAtivoTrue().stream()
                .map(p -> ProdutoResponse.from(p, null))
                .toList();
    }

    public ProdutoResponse productById(Long idProduto) {
        Produto produto = produtoRepo.findById(idProduto)
                .orElseThrow(() -> new RuntimeException("Product Not Found!"));

        FornecedorDTO fornecedorDTO = buscarFornecedorSeguro(produto.getFornecedorId());
        return ProdutoResponse.from(produto, fornecedorDTO);
    }

    public Page<ProdutoResponse> listByCategory(String nameCategory, Pageable pageable) {
        return produtoRepo.findByCategoriaNomeCategoria(nameCategory, pageable)
                .map(p -> ProdutoResponse.from(p, null));
    }

    @Transactional
    public ProdutoResponse registerProduct(ProdutoRequest req, Long categoriaId) {
        Long fornecedorId = req.resolveFornecedorId();
        if (fornecedorId == null) {
            throw new RuntimeException("Supplier must be informed");
        }

        Categoria catSearch = catRepo.findById(categoriaId)
                .orElseThrow(() -> new RuntimeException("Category Not Found"));

        FornecedorDTO fornecedor = validarFornecedor(fornecedorId);

        if (produtoRepo.existsByNomeProdutoIgnoreCase(req.nomeProduto())) {
            throw new RuntimeException("Product already registered!");
        }

        if (req.quantidadeItens() == null || req.quantidadeItens() < 0) {
            throw new RuntimeException("Invalid stock quantity");
        }

        if (req.precoCusto() == null || req.precoCusto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Cost Price must be valid");
        }

        if (req.precoVenda() == null || req.precoVenda().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Sale Price must be valid");
        }

        if (req.precoVenda().compareTo(req.precoCusto()) < 0) {
            throw new RuntimeException("Sale price cannot be lower than cost price");
        }

        Produto newProd = new Produto();
        newProd.setNomeProduto(req.nomeProduto());
        newProd.setDescricao(req.descricao());
        newProd.setQuantidadeItens(req.quantidadeItens());
        newProd.setPrecoCusto(req.precoCusto());
        newProd.setPrecoVenda(req.precoVenda());
        newProd.setCategoria(catSearch);
        newProd.setFornecedorId(fornecedor.id());
        newProd.setFornecedorNome(fornecedor.nome());
        newProd.setAtivo(req.ativo() == null || req.ativo());

        Produto saved = produtoRepo.save(newProd);
        return ProdutoResponse.from(saved, fornecedor);
    }

    @Transactional
    public ProdutoResponse alterProduct(Long idProd, ProdutoRequest prodatt, Long catId) {
        Produto productExist = produtoRepo.findById(idProd)
                .orElseThrow(() -> new RuntimeException("Product Not Found"));

        if (prodatt.nomeProduto() != null &&
                !prodatt.nomeProduto().equalsIgnoreCase(productExist.getNomeProduto())) {
            if (produtoRepo.existsByNomeProdutoIgnoreCase(prodatt.nomeProduto())) {
                throw new RuntimeException("Product already exist!");
            }
            productExist.setNomeProduto(prodatt.nomeProduto());
        }

        if (prodatt.descricao() != null) {
            productExist.setDescricao(prodatt.descricao());
        }

        if (prodatt.precoVenda() != null) {
            if (prodatt.precoVenda().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Invalid sale price");
            }
            productExist.setPrecoVenda(prodatt.precoVenda());
        }

        if (prodatt.precoCusto() != null) {
            if (prodatt.precoCusto().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Invalid cost price");
            }
            productExist.setPrecoCusto(prodatt.precoCusto());
        }

        if (productExist.getPrecoVenda().compareTo(productExist.getPrecoCusto()) < 0) {
            throw new RuntimeException("Sale price must be greater than cost price");
        }

        if (catId != null) {
            Categoria catNew = catRepo.findById(catId)
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            productExist.setCategoria(catNew);
        }

        Long newFornecedorId = prodatt.resolveFornecedorId();
        FornecedorDTO fornecedorDTO = null;
        if (newFornecedorId != null) {
            fornecedorDTO = validarFornecedor(newFornecedorId);
            productExist.setFornecedorId(fornecedorDTO.id());
            productExist.setFornecedorNome(fornecedorDTO.nome());
        }

        if (prodatt.ativo() != null) {
            productExist.setAtivo(prodatt.ativo());
        }

        Produto saved = produtoRepo.save(productExist);
        return ProdutoResponse.from(saved, fornecedorDTO);
    }

    @Transactional
    public ProdutoResponse atualizarEstoque(Long idProd, String tipo, int quantidade) {
        Produto prod = produtoRepo.findById(idProd)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (!Boolean.TRUE.equals(prod.getAtivo())) {
            throw new RuntimeException("Product Inative");
        }

        if ("SAIDA".equalsIgnoreCase(tipo)) {
            prod.exitItem(quantidade);
        } else if ("ENTRADA".equalsIgnoreCase(tipo)) {
            prod.entryItem(quantidade);
        } else {
            throw new RuntimeException("Invalid movement type: " + tipo);
        }

        Produto saved = produtoRepo.saveAndFlush(prod);
        return ProdutoResponse.from(saved, null);
    }

    @Transactional
    public void deleteProductId(Long id) {
        Produto prd = produtoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
        prd.setAtivo(false);
        produtoRepo.save(prd);
    }

    private FornecedorDTO validarFornecedor(Long fornecedorId) {
        try {
            FornecedorDTO dto = fornecedorClient.buscarPorId(fornecedorId);
            if (dto == null || dto.id() == null) {
                throw new RuntimeException("Supplier Not Found");
            }
            return dto;
        } catch (FeignException.NotFound e) {
            throw new RuntimeException("Supplier Not Found");
        } catch (FeignException e) {
            throw new RuntimeException("Erro ao consultar fornecedor-service: " + e.getMessage());
        }
    }

    private FornecedorDTO buscarFornecedorSeguro(Long fornecedorId) {
        if (fornecedorId == null) {
            return null;
        }
        try {
            return fornecedorClient.buscarPorId(fornecedorId);
        } catch (Exception e) {
            return null;
        }
    }
}
