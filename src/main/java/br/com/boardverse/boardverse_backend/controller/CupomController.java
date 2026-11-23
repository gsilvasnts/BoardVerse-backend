package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.cupom.CupomPromocionalRequestDto;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomResponseDto;
import br.com.boardverse.boardverse_backend.service.CupomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@Validated
public class CupomController {

    private final CupomService cupomService;

    @PostMapping("/v1/cupons")
    @ResponseStatus(HttpStatus.CREATED)
    public CupomResponseDto criarPromocional(@Valid @RequestBody CupomPromocionalRequestDto dto) {
        return cupomService.criarPromocional(dto);
    }

    @GetMapping("/v1/cupons")
    public List<CupomResponseDto> listarPromocionais() {
        return cupomService.listarPromocionais();
    }

    @PatchMapping("/v1/cupons/{cupomId}/inativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Integer cupomId) {
        cupomService.inativar(cupomId);
    }

    @GetMapping("/v1/cliente/{clienteId}/cupons")
    public List<CupomResponseDto> listarDoCliente(@PathVariable Integer clienteId) {
        return cupomService.listarDoCliente(clienteId);
    }
}
