package br.com.boardverse.boardverse_backend.dto.troca;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceberTrocaRequestDto {

    @NotNull(message = "Informe se os itens devem retornar ao estoque")
    private Boolean retornarEstoque;
}
