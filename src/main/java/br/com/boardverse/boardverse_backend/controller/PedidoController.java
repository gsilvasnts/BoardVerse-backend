package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.pedido.CheckoutRequestDto;
import br.com.boardverse.boardverse_backend.dto.pedido.PedidoResponseDto;
import br.com.boardverse.boardverse_backend.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Validated
public class PedidoController {

    private final PedidoService pedidoService;

    @PostMapping("/v1/cliente/{clienteId}/pedidos")
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponseDto finalizarCompra(@PathVariable Integer clienteId,
            @Valid @RequestBody CheckoutRequestDto dto) {
        return pedidoService.finalizarCompra(clienteId, dto);
    }

    @GetMapping("/v1/cliente/{clienteId}/pedidos")
    public List<PedidoResponseDto> listarDoCliente(@PathVariable Integer clienteId) {
        return pedidoService.listarDoCliente(clienteId);
    }

    @GetMapping("/v1/pedidos/{pedidoId}")
    public PedidoResponseDto buscarPorId(@PathVariable Integer pedidoId) {
        return pedidoService.buscarPorId(pedidoId);
    }
}
