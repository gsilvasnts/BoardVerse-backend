package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.produto.AlterarStatusProdutoRequestDto;
import br.com.boardverse.boardverse_backend.dto.produto.GrupoPrecificacaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoRequestDto;
import br.com.boardverse.boardverse_backend.dto.produto.ProdutoResponseDto;
import br.com.boardverse.boardverse_backend.service.ProdutoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/produtos")
@RequiredArgsConstructor
@Validated
public class ProdutoController {

    private final ProdutoService produtoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProdutoResponseDto criar(@Valid @RequestBody ProdutoRequestDto dto) {
        return produtoService.criar(dto);
    }

    @GetMapping
    public List<ProdutoResponseDto> listar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) Integer categoriaId,
            @RequestParam(required = false) Integer faixaEtaria,
            @RequestParam(required = false) Integer numeroJogadores,
            @RequestParam(required = false) Boolean ativo) {
        return produtoService.listar(titulo, marca, categoriaId, faixaEtaria, numeroJogadores, ativo);
    }

    @GetMapping("/{id}")
    public ProdutoResponseDto buscarPorId(@PathVariable Integer id) {
        return produtoService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public ProdutoResponseDto atualizar(@PathVariable Integer id, @Valid @RequestBody ProdutoRequestDto dto) {
        return produtoService.atualizar(id, dto);
    }

    @PatchMapping("/{id}/inativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Integer id, @Valid @RequestBody AlterarStatusProdutoRequestDto dto) {
        produtoService.inativar(id, dto.getMotivo());
    }

    @PatchMapping("/{id}/ativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void ativar(@PathVariable Integer id, @Valid @RequestBody AlterarStatusProdutoRequestDto dto) {
        produtoService.ativar(id, dto.getMotivo());
    }

    @GetMapping("/grupos-precificacao")
    public List<GrupoPrecificacaoResponseDto> listarGruposPrecificacao() {
        return produtoService.listarGruposPrecificacao();
    }
}
