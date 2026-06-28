package com.ruan.tarifaagua.dto.response;

import java.math.BigDecimal;

public record DetalheCalculoResponse(
        Intervalo faixa,
        Integer m3Cobrados,
        BigDecimal valorUnitario,
        BigDecimal subtotal
) {

    public record Intervalo(Integer inicio, Integer fim) {
    }
}
