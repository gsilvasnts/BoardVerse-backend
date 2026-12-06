package br.com.boardverse.boardverse_backend.dto.produto;

import java.math.BigDecimal;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GrupoPrecificacaoResponseDto {
    private Integer id;
    private String nome;
    private BigDecimal margemMinima;
}
