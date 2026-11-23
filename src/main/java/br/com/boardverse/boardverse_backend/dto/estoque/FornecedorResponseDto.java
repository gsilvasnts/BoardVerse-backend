package br.com.boardverse.boardverse_backend.dto.estoque;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FornecedorResponseDto {
    private Integer id;
    private String nome;
    private String cnpj;
    private Boolean ativo;
    private String motivoStatus;
}
