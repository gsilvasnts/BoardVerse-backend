package br.com.boardverse.boardverse_backend.dto.carrinho;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class AlterarQuantidadeCarrinhoRequestDto {

    @NotNull(message = "A quantidade é obrigatória")
    @Min(value = 1, message = "A quantidade deve ser ao menos 1. Para retirar o jogo, remova o item.")
    private Integer quantidade;
}
