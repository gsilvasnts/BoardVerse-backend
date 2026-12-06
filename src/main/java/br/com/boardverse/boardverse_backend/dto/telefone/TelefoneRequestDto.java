package br.com.boardverse.boardverse_backend.dto.telefone;

import br.com.boardverse.boardverse_backend.database.enums.TipoTelefoneEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TelefoneRequestDto {

    @NotNull(message = "O tipo do telefone é obrigatório")
    private TipoTelefoneEnum tipo;

    @NotBlank(message = "O DDD é obrigatório")
    @Pattern(regexp = "^\\d{2}$", message = "O DDD deve conter 2 dígitos")
    private String ddd;

    @NotBlank(message = "O número do telefone é obrigatório")
    @Pattern(regexp = "^\\d{8,9}$", message = "O número do telefone deve conter 8 ou 9 dígitos")
    private String numero;
}
