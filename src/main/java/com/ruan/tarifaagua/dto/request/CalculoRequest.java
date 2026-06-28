package com.ruan.tarifaagua.dto.request;

import com.ruan.tarifaagua.domain.Categoria;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record CalculoRequest(

        @NotNull(message = "A categoria e obrigatoria")
        Categoria categoria,

        @NotNull(message = "O consumo e obrigatorio")
        @PositiveOrZero(message = "O consumo nao pode ser negativo")
        Integer consumo

) {
}
