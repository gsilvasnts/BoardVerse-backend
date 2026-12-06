package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.dto.troca.ReceberTrocaRequestDto;
import br.com.boardverse.boardverse_backend.dto.troca.SolicitarTrocaRequestDto;
import br.com.boardverse.boardverse_backend.dto.troca.TrocaResponseDto;
import br.com.boardverse.boardverse_backend.service.TrocaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Validated
public class TrocaController {

    private final TrocaService trocaService;

    @PostMapping("/v1/cliente/{clienteId}/pedidos/{pedidoId}/trocas")
    @ResponseStatus(HttpStatus.CREATED)
    public TrocaResponseDto solicitar(@PathVariable Integer clienteId, @PathVariable Integer pedidoId,
            @Valid @RequestBody SolicitarTrocaRequestDto dto) {
        return trocaService.solicitar(clienteId, pedidoId, dto);
    }

    @GetMapping("/v1/cliente/{clienteId}/trocas")
    public List<TrocaResponseDto> listarDoCliente(@PathVariable Integer clienteId) {
        return trocaService.listarDoCliente(clienteId);
    }

    @GetMapping("/v1/admin/trocas")
    public List<TrocaResponseDto> listar(@RequestParam(required = false) StatusPedidoEnum status) {
        return trocaService.listar(status);
    }

    @GetMapping("/v1/admin/trocas/{trocaId}")
    public TrocaResponseDto buscarPorId(@PathVariable Integer trocaId) {
        return trocaService.buscarPorId(trocaId);
    }

    @PatchMapping("/v1/admin/trocas/{trocaId}/autorizar")
    public TrocaResponseDto autorizar(@PathVariable Integer trocaId) {
        return trocaService.autorizar(trocaId);
    }

    @PatchMapping("/v1/admin/trocas/{trocaId}/receber")
    public TrocaResponseDto confirmarRecebimento(@PathVariable Integer trocaId,
            @Valid @RequestBody ReceberTrocaRequestDto dto) {
        return trocaService.confirmarRecebimento(trocaId, dto.getRetornarEstoque());
    }
}
