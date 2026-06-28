package com.ruan.tarifaagua.controller;

import com.ruan.tarifaagua.dto.request.CalculoRequest;
import com.ruan.tarifaagua.dto.response.CalculoResponse;
import com.ruan.tarifaagua.service.CalculoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/calculos")
public class CalculoController {

    private final CalculoService service;

    public CalculoController(CalculoService service) {
        this.service = service;
    }

    @PostMapping
    public CalculoResponse calcular(@Valid @RequestBody CalculoRequest request) {
        return service.calcular(request);
    }
}
