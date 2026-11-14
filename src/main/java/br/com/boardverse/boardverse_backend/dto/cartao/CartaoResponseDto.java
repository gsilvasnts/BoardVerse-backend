package br.com.boardverse.boardverse_backend.dto.cartao;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartaoResponseDto {
    private Integer id;
    private String numeroMascarado;
    private String nomeImpresso;
    private String validade;
    private String bandeira;
    private boolean preferencial;
}
