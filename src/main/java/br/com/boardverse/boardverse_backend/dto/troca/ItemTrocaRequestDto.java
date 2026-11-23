package br.com.boardverse.boardverse_backend.dto.troca;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItemTrocaRequestDto {

    @NotNull(message = "Informe o item do pedido")
    private Integer itemPedidoId;

    @NotNull(message = "Informe a quantidade a trocar")
    @Min(value = 1, message = "A quantidade a trocar deve ser ao menos 1")
    private Integer quantidade;
}
