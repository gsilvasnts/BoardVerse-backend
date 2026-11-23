package br.com.boardverse.boardverse_backend.converter;

import org.springframework.stereotype.Component;

import br.com.boardverse.boardverse_backend.database.model.CupomEntity;
import br.com.boardverse.boardverse_backend.dto.cupom.CupomResponseDto;

@Component
public class CupomMapper {

    public CupomResponseDto toResponseDto(CupomEntity c) {
        return CupomResponseDto.builder()
                .id(c.getId())
                .nome(c.getNome())
                .codigo(c.getCodigo())
                .valor(c.getValor())
                .valorMinimoPedido(c.getValorMinimoPedido())
                .validade(c.getValidade())
                .tipoCupom(c.getTipoCupom())
                .ativo(c.getAtivo())
                .utilizado(c.getUtilizado())
                .pedidoOrigemId(c.getPedidoOrigem() != null ? c.getPedidoOrigem().getId() : null)
                .build();
    }
}
