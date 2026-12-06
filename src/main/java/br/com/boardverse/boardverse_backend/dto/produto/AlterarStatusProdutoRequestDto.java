package br.com.boardverse.boardverse_backend.dto.produto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlterarStatusProdutoRequestDto {

    @NotBlank(message = "A justificativa é obrigatória")
    private String motivo;
}
