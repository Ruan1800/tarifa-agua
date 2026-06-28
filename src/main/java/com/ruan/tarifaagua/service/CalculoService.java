package com.ruan.tarifaagua.service;

import com.ruan.tarifaagua.domain.CategoriaTarifaria;
import com.ruan.tarifaagua.domain.FaixaConsumo;
import com.ruan.tarifaagua.dto.request.CalculoRequest;
import com.ruan.tarifaagua.dto.response.CalculoResponse;
import com.ruan.tarifaagua.dto.response.DetalheCalculoResponse;
import com.ruan.tarifaagua.exception.RegraNegocioException;
import com.ruan.tarifaagua.repository.CategoriaTarifariaRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CalculoService {

    private final CategoriaTarifariaRepository repository;

    public CalculoService(CategoriaTarifariaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CalculoResponse calcular(CalculoRequest request) {
        CategoriaTarifaria categoria = repository.buscarVigentePorCategoria(request.categoria())
                .orElseThrow(() -> new RegraNegocioException(
                        "Nao ha tabela tarifaria ativa para a categoria " + request.categoria()));

        List<FaixaConsumo> faixas = categoria.getFaixas().stream()
                .sorted(Comparator.comparingInt(FaixaConsumo::getInicio))
                .toList();

        int consumo = request.consumo();

        int consumoMaximo = faixas.getLast().getFim();
        if (consumo > consumoMaximo) {
            throw new RegraNegocioException(
                    "O consumo informado (" + consumo + " m3) excede a cobertura da categoria "
                            + request.categoria() + ", cujo limite e " + consumoMaximo + " m3");
        }

        BigDecimal valorTotal = BigDecimal.ZERO;
        List<DetalheCalculoResponse> detalhamento = new ArrayList<>();

        for (FaixaConsumo faixa : faixas) {
            if (consumo < faixa.getInicio()) {
                break;
            }

            int teto = Math.min(consumo, faixa.getFim());
            int piso = faixa.getInicio() == 0 ? 1 : faixa.getInicio();
            int m3Cobrados = teto - piso + 1;
            BigDecimal subtotal = faixa.getValorUnitario()
                    .multiply(BigDecimal.valueOf(m3Cobrados))
                    .setScale(2, RoundingMode.HALF_UP);
            valorTotal = valorTotal.add(subtotal);

            detalhamento.add(new DetalheCalculoResponse(
                    new DetalheCalculoResponse.Intervalo(faixa.getInicio(), faixa.getFim()),
                    m3Cobrados,
                    faixa.getValorUnitario().setScale(2, RoundingMode.HALF_UP),
                    subtotal));
        }

        return new CalculoResponse(
                request.categoria(),
                consumo,
                valorTotal.setScale(2, RoundingMode.HALF_UP),
                detalhamento);
    }
}
