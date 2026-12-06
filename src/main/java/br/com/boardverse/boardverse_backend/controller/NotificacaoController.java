package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.notificacao.NotificacaoResponseDto;
import br.com.boardverse.boardverse_backend.service.NotificacaoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/cliente/{clienteId}/notificacoes")
@RequiredArgsConstructor
public class NotificacaoController {

    private final NotificacaoService notificacaoService;

    @GetMapping
    public List<NotificacaoResponseDto> listar(@PathVariable Integer clienteId) {
        return notificacaoService.listar(clienteId);
    }

    @PatchMapping("/{notificacaoId}/lida")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarComoLida(@PathVariable Integer clienteId, @PathVariable Integer notificacaoId) {
        notificacaoService.marcarComoLida(clienteId, notificacaoId);
    }
}
