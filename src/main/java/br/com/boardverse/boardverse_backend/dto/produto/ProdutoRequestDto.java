package br.com.boardverse.boardverse_backend.dto.produto;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProdutoRequestDto {

    @NotBlank(message = "O título é obrigatório")
    private String titulo;

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 2000, message = "A descrição deve ter no máximo 2000 caracteres")
    private String descricao;

    @NotNull(message = "O preço é obrigatório")
    @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
    private BigDecimal preco;

    @NotNull(message = "O ano de lançamento é obrigatório")
    @Min(value = 1800, message = "O ano de lançamento é inválido")
    private Integer anoLancamento;

    @NotBlank(message = "A edição é obrigatória")
    private String edicao;

    @NotBlank(message = "A marca é obrigatória")
    private String marca;

    @NotEmpty(message = "Informe ao menos uma categoria")
    private Set<Integer> categoriaIds;

    @NotNull(message = "O número mínimo de jogadores é obrigatório")
    @Min(value = 1, message = "O número mínimo de jogadores deve ser ao menos 1")
    private Integer minJogadores;

    @NotNull(message = "O número máximo de jogadores é obrigatório")
    @Min(value = 1, message = "O número máximo de jogadores deve ser ao menos 1")
    private Integer maxJogadores;

    @NotNull(message = "A faixa etária é obrigatória")
    @Min(value = 0, message = "A faixa etária não pode ser negativa")
    private Integer faixaEtaria;

    @NotNull(message = "O tempo mínimo de partida é obrigatório")
    @Min(value = 1, message = "O tempo mínimo de partida deve ser ao menos 1 minuto")
    private Integer minTempo;

    @NotNull(message = "O tempo máximo de partida é obrigatório")
    @Min(value = 1, message = "O tempo máximo de partida deve ser ao menos 1 minuto")
    private Integer maxTempo;

    @NotNull(message = "O grupo de precificação é obrigatório")
    private Integer grupoPrecificacaoId;
}
