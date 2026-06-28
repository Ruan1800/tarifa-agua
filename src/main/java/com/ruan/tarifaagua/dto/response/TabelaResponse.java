package com.ruan.tarifaagua.dto.response;

import com.ruan.tarifaagua.domain.TabelaTarifaria;
import java.time.LocalDate;
import java.util.List;

public record TabelaResponse(
        Long id,
        String nome,
        LocalDate dataVigencia,
        boolean ativo,
        List<CategoriaResponse> categorias
) {

    public static TabelaResponse de(TabelaTarifaria tabela) {
        List<CategoriaResponse> categorias = tabela.getCategorias().stream()
                .map(CategoriaResponse::de)
                .toList();
        return new TabelaResponse(
                tabela.getId(),
                tabela.getNome(),
                tabela.getDataVigencia(),
                tabela.isAtivo(),
                categorias);
    }
}
