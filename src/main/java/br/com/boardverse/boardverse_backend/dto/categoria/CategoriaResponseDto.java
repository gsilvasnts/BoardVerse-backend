package br.com.boardverse.boardverse_backend.dto.categoria;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoriaResponseDto {
    private Integer id;
    private String nome;
    private String descricao;
}
