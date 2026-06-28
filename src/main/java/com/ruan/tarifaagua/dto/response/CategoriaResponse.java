package com.ruan.tarifaagua.dto.response;

import com.ruan.tarifaagua.domain.Categoria;
import com.ruan.tarifaagua.domain.CategoriaTarifaria;
import java.util.List;

public record CategoriaResponse(
        Categoria categoria,
        List<FaixaResponse> faixas
) {

    public static CategoriaResponse de(CategoriaTarifaria categoria) {
        List<FaixaResponse> faixas = categoria.getFaixas().stream()
                .map(FaixaResponse::de)
                .toList();
        return new CategoriaResponse(categoria.getCategoria(), faixas);
    }
}
