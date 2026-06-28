package com.ruan.tarifaagua.controller;

import com.ruan.tarifaagua.dto.request.CriarTabelaRequest;
import com.ruan.tarifaagua.dto.response.TabelaResponse;
import com.ruan.tarifaagua.service.TabelaTarifariaService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tabelas-tarifarias")
public class TabelaTarifariaController {

    private final TabelaTarifariaService service;

    public TabelaTarifariaController(TabelaTarifariaService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TabelaResponse> criar(@Valid @RequestBody CriarTabelaRequest request) {
        TabelaResponse criada = service.criar(request);
        return ResponseEntity
                .created(URI.create("/api/tabelas-tarifarias/" + criada.id()))
                .body(criada);
    }

    @GetMapping
    public List<TabelaResponse> listar() {
        return service.listar();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
