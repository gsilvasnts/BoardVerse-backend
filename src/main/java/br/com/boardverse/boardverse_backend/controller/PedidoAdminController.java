package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.dto.pedido.PedidoResponseDto;
import br.com.boardverse.boardverse_backend.service.PedidoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/admin/pedidos")
@RequiredArgsConstructor
public class PedidoAdminController {

    private final PedidoService pedidoService;

    @GetMapping
    public List<PedidoResponseDto> listar(@RequestParam(required = false) StatusPedidoEnum status) {
        return pedidoService.listar(status);
    }

    @PatchMapping("/{pedidoId}/aprovar")
    public PedidoResponseDto aprovar(@PathVariable Integer pedidoId) {
        return pedidoService.aprovar(pedidoId);
    }

    @PatchMapping("/{pedidoId}/reprovar")
    public PedidoResponseDto reprovar(@PathVariable Integer pedidoId) {
        return pedidoService.reprovar(pedidoId);
    }

    @PatchMapping("/{pedidoId}/despachar")
    public PedidoResponseDto despachar(@PathVariable Integer pedidoId) {
        return pedidoService.despachar(pedidoId);
    }

    @PatchMapping("/{pedidoId}/entregar")
    public PedidoResponseDto confirmarEntrega(@PathVariable Integer pedidoId) {
        return pedidoService.confirmarEntrega(pedidoId);
    }
}
