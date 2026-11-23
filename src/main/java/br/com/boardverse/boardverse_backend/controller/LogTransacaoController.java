package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.auditoria.LogTransacaoResponseDto;
import br.com.boardverse.boardverse_backend.service.LogTransacaoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/admin/logs")
@RequiredArgsConstructor
public class LogTransacaoController {

    private final LogTransacaoService logTransacaoService;

    @GetMapping
    public List<LogTransacaoResponseDto> listar(@RequestParam(required = false) String entidade,
            @RequestParam(required = false) String entidadeId,
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) Integer limite) {
        return logTransacaoService.listar(entidade, entidadeId, usuario, limite);
    }
}
