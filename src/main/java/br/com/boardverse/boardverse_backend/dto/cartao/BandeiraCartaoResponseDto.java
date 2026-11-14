package br.com.boardverse.boardverse_backend.dto.cartao;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BandeiraCartaoResponseDto {
    private Integer id;
    private String nome;
}
