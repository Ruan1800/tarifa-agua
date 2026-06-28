package com.ruan.tarifaagua.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

public record CriarTabelaRequest(

        @NotBlank(message = "O nome da tabela e obrigatorio")
        String nome,

        @NotNull(message = "A data de vigencia e obrigatoria")
        LocalDate dataVigencia,

        @NotEmpty(message = "A tabela deve ter ao menos uma categoria")
        @Valid
        List<CategoriaRequest> categorias

) {
}
