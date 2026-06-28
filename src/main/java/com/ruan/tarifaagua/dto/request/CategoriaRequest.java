package com.ruan.tarifaagua.dto.request;

import com.ruan.tarifaagua.domain.Categoria;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CategoriaRequest(

        @NotNull(message = "A categoria e obrigatoria")
        Categoria categoria,

        @NotEmpty(message = "A categoria deve ter ao menos uma faixa de consumo")
        @Valid
        List<FaixaRequest> faixas

) {
}
