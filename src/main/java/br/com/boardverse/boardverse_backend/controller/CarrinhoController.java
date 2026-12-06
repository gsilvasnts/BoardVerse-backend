package br.com.boardverse.boardverse_backend.controller;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.carrinho.AdicionarItemCarrinhoRequestDto;
import br.com.boardverse.boardverse_backend.dto.carrinho.AlterarQuantidadeCarrinhoRequestDto;
import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.dto.carrinho.CarrinhoResponseDto;
import br.com.boardverse.boardverse_backend.dto.frete.FreteResponseDto;
import br.com.boardverse.boardverse_backend.service.CarrinhoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/carrinho/{clienteId}")
@RequiredArgsConstructor
@Validated
public class CarrinhoController {

    private final CarrinhoService carrinhoService;

    @GetMapping
    public CarrinhoResponseDto buscarCarrinho(@PathVariable Integer clienteId) {
        return carrinhoService.buscarCarrinho(clienteId);
    }

    @GetMapping("/frete")
    public FreteResponseDto simularFrete(@PathVariable Integer clienteId,
            @RequestParam(required = false) Integer enderecoId,
            @RequestParam(required = false) EstadoEnum uf) {
        return carrinhoService.simularFrete(clienteId, enderecoId, uf);
    }

    @PostMapping("/itens")
    public CarrinhoResponseDto adicionarItem(@PathVariable Integer clienteId,
            @Valid @RequestBody AdicionarItemCarrinhoRequestDto request) {
        return carrinhoService.adicionarItem(clienteId, request.getProdutoId(), request.getQuantidade());
    }

    @PutMapping("/itens/{itemId}")
    public CarrinhoResponseDto alterarQuantidade(@PathVariable Integer clienteId, @PathVariable Integer itemId,
            @Valid @RequestBody AlterarQuantidadeCarrinhoRequestDto request) {
        return carrinhoService.alterarQuantidade(clienteId, itemId, request.getQuantidade());
    }

    @DeleteMapping("/itens/{itemId}")
    public CarrinhoResponseDto removerItem(@PathVariable Integer clienteId, @PathVariable Integer itemId) {
        return carrinhoService.removerItem(clienteId, itemId);
    }
}
