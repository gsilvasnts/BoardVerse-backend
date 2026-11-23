package br.com.boardverse.boardverse_backend.dto.frete;

import java.math.BigDecimal;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.enums.RegiaoEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FreteResponseDto {
    private EstadoEnum uf;
    private RegiaoEnum regiao;
    private Integer quantidadeJogos;
    private BigDecimal valorBase;
    private BigDecimal valorPorUnidade;
    private BigDecimal valorFrete;
}
