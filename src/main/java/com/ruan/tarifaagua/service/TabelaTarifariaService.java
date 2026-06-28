package com.ruan.tarifaagua.service;

import com.ruan.tarifaagua.domain.CategoriaTarifaria;
import com.ruan.tarifaagua.domain.FaixaConsumo;
import com.ruan.tarifaagua.domain.TabelaTarifaria;
import com.ruan.tarifaagua.dto.request.CategoriaRequest;
import com.ruan.tarifaagua.dto.request.CriarTabelaRequest;
import com.ruan.tarifaagua.dto.request.FaixaRequest;
import com.ruan.tarifaagua.dto.response.TabelaResponse;
import com.ruan.tarifaagua.exception.RecursoNaoEncontradoException;
import com.ruan.tarifaagua.exception.RegraNegocioException;
import com.ruan.tarifaagua.repository.TabelaTarifariaRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TabelaTarifariaService {

    private final TabelaTarifariaRepository repository;
    private final FaixaValidator faixaValidator;

    public TabelaTarifariaService(TabelaTarifariaRepository repository, FaixaValidator faixaValidator) {
        this.repository = repository;
        this.faixaValidator = faixaValidator;
    }

    @Transactional
    public TabelaResponse criar(CriarTabelaRequest request) {
        TabelaTarifaria tabela = new TabelaTarifaria();
        tabela.setNome(request.nome());
        tabela.setDataVigencia(request.dataVigencia());
        tabela.setAtivo(true);

        Set<com.ruan.tarifaagua.domain.Categoria> jaInformadas = new HashSet<>();

        for (CategoriaRequest categoriaRequest : request.categorias()) {
            if (!jaInformadas.add(categoriaRequest.categoria())) {
                throw new RegraNegocioException(
                        "A categoria " + categoriaRequest.categoria() + " foi informada mais de uma vez");
            }

            faixaValidator.validar(categoriaRequest.categoria(), categoriaRequest.faixas());

            CategoriaTarifaria categoria = new CategoriaTarifaria();
            categoria.setCategoria(categoriaRequest.categoria());

            for (FaixaRequest faixaRequest : categoriaRequest.faixas()) {
                FaixaConsumo faixa = new FaixaConsumo();
                faixa.setInicio(faixaRequest.inicio());
                faixa.setFim(faixaRequest.fim());
                faixa.setValorUnitario(faixaRequest.valorUnitario());
                categoria.adicionarFaixa(faixa);
            }

            tabela.adicionarCategoria(categoria);
        }

        return TabelaResponse.de(repository.save(tabela));
    }

    @Transactional(readOnly = true)
    public List<TabelaResponse> listar() {
        return repository.findByAtivoTrue().stream()
                .map(TabelaResponse::de)
                .toList();
    }

    @Transactional
    public void excluir(Long id) {
        TabelaTarifaria tabela = repository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Tabela tarifaria nao encontrada: " + id));
        tabela.setAtivo(false);
    }
}
