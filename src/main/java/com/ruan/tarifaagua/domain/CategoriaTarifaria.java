package com.ruan.tarifaagua.domain;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categoria_tarifaria")
public class CategoriaTarifaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tabela_id", nullable = false)
    private TabelaTarifaria tabela;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Categoria categoria;

    @OneToMany(mappedBy = "categoria", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("inicio ASC")
    private List<FaixaConsumo> faixas = new ArrayList<>();

    public void adicionarFaixa(FaixaConsumo faixa) {
        faixa.setCategoria(this);
        this.faixas.add(faixa);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TabelaTarifaria getTabela() {
        return tabela;
    }

    public void setTabela(TabelaTarifaria tabela) {
        this.tabela = tabela;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public List<FaixaConsumo> getFaixas() {
        return faixas;
    }

    public void setFaixas(List<FaixaConsumo> faixas) {
        this.faixas = faixas;
    }
}
