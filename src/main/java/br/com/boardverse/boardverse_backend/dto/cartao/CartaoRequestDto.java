package br.com.boardverse.boardverse_backend.dto.cartao;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartaoRequestDto {

    @NotBlank(message = "O número do cartão é obrigatório")
    @Pattern(regexp = "^\\d{13,19}$", message = "O número do cartão deve conter de 13 a 19 dígitos")
    private String numero;

    @NotBlank(message = "O nome impresso no cartão é obrigatório")
    private String nomeImpresso;

    @NotBlank(message = "A validade é obrigatória")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "A validade deve estar no formato MM/AA")
    private String validade;

    @NotNull(message = "A bandeira é obrigatória")
    private Integer bandeiraId;

    @NotBlank(message = "O código de segurança (CVV) é obrigatório")
    @Pattern(regexp = "^\\d{3,4}$", message = "O CVV deve conter 3 ou 4 dígitos")
    private String cvv;

    private Boolean preferencial;
}
