package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.boardverse.boardverse_backend.dto.cartao.BandeiraCartaoResponseDto;
import br.com.boardverse.boardverse_backend.service.BandeiraCartaoService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/bandeiras")
@RequiredArgsConstructor
public class BandeiraCartaoController {

    private final BandeiraCartaoService bandeiraCartaoService;

    @GetMapping
    public List<BandeiraCartaoResponseDto> listar() {
        return bandeiraCartaoService.listarTodas();
    }
}
