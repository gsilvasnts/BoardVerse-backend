package br.com.boardverse.boardverse_backend.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import br.com.boardverse.boardverse_backend.config.ParametrosSistema;
import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.dto.frete.FreteResponseDto;
import br.com.boardverse.boardverse_backend.exception.BadRequestException;

@Service
public class FreteService {

    public FreteResponseDto calcular(EstadoEnum uf, int quantidadeJogos) {
        if (uf == null) {
            throw new BadRequestException("Informe a UF do endereço de entrega para calcular o frete");
        }
        if (quantidadeJogos <= 0) {
            throw new BadRequestException("Não há jogos para calcular o frete");
        }
        BigDecimal base = ParametrosSistema.FRETE_BASE_POR_REGIAO.get(uf.getRegiao());
        BigDecimal valor = base.add(ParametrosSistema.FRETE_POR_UNIDADE.multiply(BigDecimal.valueOf(quantidadeJogos)));
        return FreteResponseDto.builder()
                .uf(uf)
                .regiao(uf.getRegiao())
                .quantidadeJogos(quantidadeJogos)
                .valorBase(base)
                .valorPorUnidade(ParametrosSistema.FRETE_POR_UNIDADE)
                .valorFrete(valor)
                .build();
    }
}
