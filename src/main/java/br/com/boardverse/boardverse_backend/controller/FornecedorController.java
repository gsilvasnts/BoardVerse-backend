package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.estoque.AlterarStatusFornecedorRequestDto;
import br.com.boardverse.boardverse_backend.dto.estoque.FornecedorRequestDto;
import br.com.boardverse.boardverse_backend.dto.estoque.FornecedorResponseDto;
import br.com.boardverse.boardverse_backend.service.FornecedorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/fornecedores")
@RequiredArgsConstructor
@Validated
public class FornecedorController {

    private final FornecedorService fornecedorService;

    @GetMapping
    public List<FornecedorResponseDto> listar(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String cnpj,
            @RequestParam(required = false) Boolean ativo) {
        return fornecedorService.listar(nome, cnpj, ativo);
    }

    @GetMapping("/{id}")
    public FornecedorResponseDto buscarPorId(@PathVariable Integer id) {
        return fornecedorService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FornecedorResponseDto criar(@Valid @RequestBody FornecedorRequestDto dto) {
        return fornecedorService.criar(dto);
    }

    @PatchMapping("/{id}/inativar")
    public FornecedorResponseDto inativar(@PathVariable Integer id,
            @Valid @RequestBody AlterarStatusFornecedorRequestDto dto) {
        return fornecedorService.inativar(id, dto.getMotivo());
    }

    @PatchMapping("/{id}/ativar")
    public FornecedorResponseDto ativar(@PathVariable Integer id,
            @Valid @RequestBody AlterarStatusFornecedorRequestDto dto) {
        return fornecedorService.ativar(id, dto.getMotivo());
    }
}
