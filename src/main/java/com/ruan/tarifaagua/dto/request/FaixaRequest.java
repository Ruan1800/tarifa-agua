package com.ruan.tarifaagua.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record FaixaRequest(

        @NotNull(message = "O inicio da faixa e obrigatorio")
        @PositiveOrZero(message = "O inicio da faixa nao pode ser negativo")
        Integer inicio,

        @NotNull(message = "O fim da faixa e obrigatorio")
        Integer fim,

        @NotNull(message = "O valor unitario e obrigatorio")
        @PositiveOrZero(message = "O valor unitario nao pode ser negativo")
        BigDecimal valorUnitario

) {
}
