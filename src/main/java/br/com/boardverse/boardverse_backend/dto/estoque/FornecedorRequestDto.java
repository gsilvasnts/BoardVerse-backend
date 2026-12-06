package br.com.boardverse.boardverse_backend.dto.estoque;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FornecedorRequestDto {

    @NotBlank(message = "O nome do fornecedor é obrigatório")
    private String nome;

    @Pattern(regexp = "^\\d{14}$", message = "O CNPJ deve conter 14 dígitos")
    private String cnpj;
}
