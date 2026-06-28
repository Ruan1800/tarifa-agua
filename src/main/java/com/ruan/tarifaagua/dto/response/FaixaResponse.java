package com.ruan.tarifaagua.dto.response;

import com.ruan.tarifaagua.domain.FaixaConsumo;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record FaixaResponse(
        Integer inicio,
        Integer fim,
        BigDecimal valorUnitario
) {

    public static FaixaResponse de(FaixaConsumo faixa) {
        return new FaixaResponse(
                faixa.getInicio(),
                faixa.getFim(),
                faixa.getValorUnitario().setScale(2, RoundingMode.HALF_UP));
    }
}
