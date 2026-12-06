package br.com.boardverse.boardverse_backend.dto.troca;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SolicitarTrocaRequestDto {

    @NotBlank(message = "Informe o motivo da troca")
    @Size(max = 500, message = "O motivo deve ter no máximo 500 caracteres")
    private String motivo;

    @Valid
    private List<ItemTrocaRequestDto> itens;
}
