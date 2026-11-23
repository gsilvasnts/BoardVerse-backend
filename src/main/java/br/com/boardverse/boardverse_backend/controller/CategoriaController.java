package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaRequestDto;
import br.com.boardverse.boardverse_backend.dto.categoria.CategoriaResponseDto;
import br.com.boardverse.boardverse_backend.service.CategoriaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/categoria")
@RequiredArgsConstructor
@Validated
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping
    public List<CategoriaResponseDto> listar(@RequestParam(required = false) String nome,
            @RequestParam(required = false) String descricao) {
        return categoriaService.listarTodas(nome, descricao);
    }

    @GetMapping("/{id}")
    public CategoriaResponseDto buscarPorId(@PathVariable Integer id) {
        return categoriaService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponseDto criar(@Valid @RequestBody CategoriaRequestDto dto) {
        return categoriaService.criar(dto);
    }

    @PutMapping("/{id}")
    public CategoriaResponseDto atualizar(@PathVariable Integer id, @Valid @RequestBody CategoriaRequestDto dto) {
        return categoriaService.atualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Integer id) {
        categoriaService.excluir(id);
    }
}
