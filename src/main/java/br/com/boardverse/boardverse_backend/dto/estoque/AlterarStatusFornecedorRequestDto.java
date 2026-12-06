package br.com.boardverse.boardverse_backend.dto.estoque;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AlterarStatusFornecedorRequestDto {

    @NotBlank(message = "A justificativa é obrigatória")
    @Size(max = 500, message = "A justificativa deve ter no máximo 500 caracteres")
    private String motivo;
}
