package com.ruan.tarifaagua.service;

import com.ruan.tarifaagua.domain.Categoria;
import com.ruan.tarifaagua.dto.request.FaixaRequest;
import com.ruan.tarifaagua.exception.RegraNegocioException;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class FaixaValidator {

    public void validar(Categoria categoria, List<FaixaRequest> faixas) {
        List<FaixaRequest> ordenadas = faixas.stream()
                .sorted(Comparator.comparingInt(FaixaRequest::inicio))
                .toList();

        for (FaixaRequest faixa : ordenadas) {
            if (faixa.inicio() >= faixa.fim()) {
                throw new RegraNegocioException(
                        "Faixa invalida na categoria " + categoria
                                + ": o inicio (" + faixa.inicio() + ") deve ser menor que o fim ("
                                + faixa.fim() + ")");
            }
        }

        FaixaRequest primeira = ordenadas.getFirst();
        if (primeira.inicio() != 0) {
            throw new RegraNegocioException(
                    "A cobertura da categoria " + categoria + " deve iniciar em 0 m3");
        }

        for (int i = 1; i < ordenadas.size(); i++) {
            FaixaRequest anterior = ordenadas.get(i - 1);
            FaixaRequest atual = ordenadas.get(i);

            if (atual.inicio() <= anterior.fim()) {
                throw new RegraNegocioException(
                        "Faixas sobrepostas na categoria " + categoria
                                + ": a faixa que comeca em " + atual.inicio()
                                + " cruza com a faixa que termina em " + anterior.fim());
            }

            if (atual.inicio() != anterior.fim() + 1) {
                throw new RegraNegocioException(
                        "Cobertura incompleta na categoria " + categoria
                                + ": ha um vazio entre " + anterior.fim() + " e " + atual.inicio());
            }
        }
    }
}
