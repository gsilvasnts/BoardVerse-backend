package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.estoque.EntradaEstoqueRequestDto;
import br.com.boardverse.boardverse_backend.dto.estoque.EntradaEstoqueResponseDto;
import br.com.boardverse.boardverse_backend.dto.estoque.EstoqueResponseDto;
import br.com.boardverse.boardverse_backend.service.EstoqueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/estoque")
@RequiredArgsConstructor
@Validated
public class EstoqueController {

    private final EstoqueService estoqueService;

    @PostMapping("/entradas")
    @ResponseStatus(HttpStatus.CREATED)
    public EntradaEstoqueResponseDto registrarEntrada(@Valid @RequestBody EntradaEstoqueRequestDto dto) {
        return estoqueService.registrarEntrada(dto);
    }

    @GetMapping("/entradas")
    public List<EntradaEstoqueResponseDto> listarEntradas(@RequestParam(required = false) Integer produtoId) {
        return estoqueService.listarEntradas(produtoId);
    }

    @GetMapping("/{produtoId}")
    public EstoqueResponseDto consultar(@PathVariable Integer produtoId) {
        return estoqueService.consultar(produtoId);
    }
}
