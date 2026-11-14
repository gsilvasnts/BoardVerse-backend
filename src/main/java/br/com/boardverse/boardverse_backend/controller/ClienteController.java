package br.com.boardverse.boardverse_backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import br.com.boardverse.boardverse_backend.dto.cartao.CartaoRequestDto;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.cliente.AlterarSenhaRequestDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteRequestDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteResponseDto;
import br.com.boardverse.boardverse_backend.dto.cliente.ClienteUpdateRequestDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoRequestDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoResponseDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneRequestDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneResponseDto;
import br.com.boardverse.boardverse_backend.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/v1/cliente")
@RequiredArgsConstructor
@Validated
public class ClienteController {

    private final ClienteService clienteService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteResponseDto cadastrarCliente(@Valid @RequestBody ClienteRequestDto clienteDto) {
        return clienteService.cadastrarCliente(clienteDto);
    }

    @GetMapping("/{clienteId}")
    public ClienteResponseDto buscarPorId(@PathVariable Integer clienteId) {
        return clienteService.buscarPorId(clienteId);
    }

    @GetMapping
    public List<ClienteResponseDto> listar(
            @RequestParam(required = false) String nome,
            @RequestParam(required = false) String cpf,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) Boolean ativo) {
        return clienteService.listar(nome, cpf, email, codigo, ativo);
    }

    @PutMapping("/{clienteId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void atualizar(@PathVariable Integer clienteId, @Valid @RequestBody ClienteUpdateRequestDto clienteDto) {
        clienteService.atualizar(clienteId, clienteDto);
    }

    @PatchMapping("/{clienteId}/inativar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Integer clienteId) {
        clienteService.inativar(clienteId);
    }

    @PatchMapping("/{clienteId}/senha")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void alterarSenha(@PathVariable Integer clienteId, @Valid @RequestBody AlterarSenhaRequestDto dto) {
        clienteService.alterarSenha(clienteId, dto);
    }

    @PostMapping("/{clienteId}/telefones")
    @ResponseStatus(HttpStatus.CREATED)
    public TelefoneResponseDto adicionarTelefone(@PathVariable Integer clienteId,
            @Valid @RequestBody TelefoneRequestDto dto) {
        return clienteService.adicionarTelefone(clienteId, dto);
    }

    @PutMapping("/{clienteId}/telefones/{telefoneId}")
    public TelefoneResponseDto atualizarTelefone(@PathVariable Integer clienteId, @PathVariable Integer telefoneId,
            @Valid @RequestBody TelefoneRequestDto dto) {
        return clienteService.atualizarTelefone(clienteId, telefoneId, dto);
    }

    @DeleteMapping("/{clienteId}/telefones/{telefoneId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerTelefone(@PathVariable Integer clienteId, @PathVariable Integer telefoneId) {
        clienteService.removerTelefone(clienteId, telefoneId);
    }

    @GetMapping("/{clienteId}/enderecos")
    public List<EnderecoResponseDto> listarEnderecos(@PathVariable Integer clienteId) {
        return clienteService.listarEnderecos(clienteId);
    }

    @PostMapping("/{clienteId}/enderecos")
    @ResponseStatus(HttpStatus.CREATED)
    public EnderecoResponseDto adicionarEndereco(@PathVariable Integer clienteId,
            @Valid @RequestBody EnderecoRequestDto dto) {
        return clienteService.adicionarEndereco(clienteId, dto);
    }

    @PutMapping("/{clienteId}/enderecos/{enderecoId}")
    public EnderecoResponseDto atualizarEndereco(@PathVariable Integer clienteId, @PathVariable Integer enderecoId,
            @Valid @RequestBody EnderecoRequestDto dto) {
        return clienteService.atualizarEndereco(clienteId, enderecoId, dto);
    }

    @DeleteMapping("/{clienteId}/enderecos/{enderecoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerEndereco(@PathVariable Integer clienteId, @PathVariable Integer enderecoId) {
        clienteService.removerEndereco(clienteId, enderecoId);
    }

    @GetMapping("/{clienteId}/cartoes")
    public List<CartaoResponseDto> listarCartoes(@PathVariable Integer clienteId) {
        return clienteService.listarCartoes(clienteId);
    }

    @PostMapping("/{clienteId}/cartoes")
    @ResponseStatus(HttpStatus.CREATED)
    public CartaoResponseDto adicionarCartao(@PathVariable Integer clienteId,
            @Valid @RequestBody CartaoRequestDto dto) {
        return clienteService.adicionarCartao(clienteId, dto);
    }

    @PutMapping("/{clienteId}/cartoes/{cartaoId}")
    public CartaoResponseDto atualizarCartao(@PathVariable Integer clienteId, @PathVariable Integer cartaoId,
            @Valid @RequestBody CartaoRequestDto dto) {
        return clienteService.atualizarCartao(clienteId, cartaoId, dto);
    }

    @PatchMapping("/{clienteId}/cartoes/{cartaoId}/preferencial")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void definirCartaoPreferencial(@PathVariable Integer clienteId, @PathVariable Integer cartaoId) {
        clienteService.definirCartaoPreferencial(clienteId, cartaoId);
    }

    @DeleteMapping("/{clienteId}/cartoes/{cartaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerCartao(@PathVariable Integer clienteId, @PathVariable Integer cartaoId) {
        clienteService.removerCartao(clienteId, cartaoId);
    }
}
