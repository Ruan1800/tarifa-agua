package com.ruan.tarifaagua.dto.response;

import com.ruan.tarifaagua.domain.Categoria;
import java.math.BigDecimal;
import java.util.List;

public record CalculoResponse(
        Categoria categoria,
        Integer consumoTotal,
        BigDecimal valorTotal,
        List<DetalheCalculoResponse> detalhamento
) {
}
