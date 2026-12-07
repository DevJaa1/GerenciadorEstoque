package com.estoque.produto.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

@Entity
@Table(name = "produto")
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "O nome do produto é obrigatório")
    @Column(nullable = false)
    private String nomeProduto;

    @NotBlank(message = "A descrição do produto é obrigatória")
    @Column(nullable = false)
    private String descricao;

    @NotNull(message = "A quantidade em estoque é obrigatória")
    @PositiveOrZero(message = "A quantidade não pode ser negativa")
    @Column(nullable = false)
    private Integer quantidadeItens;

    @NotNull(message = "O status do produto é obrigatório")
    @Column(nullable = false)
    private Boolean ativo;

    @NotNull(message = "O preço de venda é obrigatório")
    @Column(nullable = false, precision = 10, scale = 2)
    @PositiveOrZero
    private BigDecimal precoVenda;

    @NotNull(message = "O preço de custo é obrigatório")
    @Column(nullable = false, precision = 10, scale = 2)
    @PositiveOrZero
    private BigDecimal precoCusto;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    @Column(name = "fornecedor_id", nullable = false)
    private Long fornecedorId;

    @Column(name = "fornecedor_nome")
    private String fornecedorNome;

    @Version
    @Column(nullable = false)
    private Long version = 0L;

    public Produto() {
    }

    public Produto(String nomeProduto,
                   String descricao,
                   Integer quantidadeItens,
                   Boolean ativo,
                   BigDecimal precoCusto,
                   BigDecimal precoVenda) {
        this.nomeProduto = nomeProduto;
        this.descricao = descricao;
        this.quantidadeItens = quantidadeItens;
        this.ativo = ativo;
        this.precoCusto = precoCusto;
        this.precoVenda = precoVenda;
    }

    public void entryItem(Integer amount) {
        if (amount == null || amount <= 0) {
            throw new RuntimeException("Amount must be greater than 0.");
        }
        int atual = (this.quantidadeItens == null) ? 0 : this.quantidadeItens;
        this.quantidadeItens = atual + amount;
    }

    public void exitItem(Integer amount) {
        if (amount == null || amount <= 0) {
            throw new RuntimeException("Amount Invalid!");
        }
        int atual = (this.quantidadeItens == null) ? 0 : this.quantidadeItens;
        if (atual < amount) {
            throw new RuntimeException("Stock insufficient! Available: " + atual);
        }
        this.quantidadeItens = atual - amount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Integer getQuantidadeItens() {
        return quantidadeItens;
    }

    public void setQuantidadeItens(Integer quantidadeItens) {
        this.quantidadeItens = quantidadeItens;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    public BigDecimal getPrecoCusto() {
        return precoCusto;
    }

    public void setPrecoCusto(BigDecimal precoCusto) {
        this.precoCusto = precoCusto;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    public void setFornecedorId(Long fornecedorId) {
        this.fornecedorId = fornecedorId;
    }

    public String getFornecedorNome() {
        return fornecedorNome;
    }

    public void setFornecedorNome(String fornecedorNome) {
        this.fornecedorNome = fornecedorNome;
    }

    public Long getVersion() {
        return version;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Produto other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
