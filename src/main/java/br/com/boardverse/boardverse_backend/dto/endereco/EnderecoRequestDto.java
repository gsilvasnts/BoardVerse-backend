package br.com.boardverse.boardverse_backend.dto.endereco;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoEnderecoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoLogradouroEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoResidenciaEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnderecoRequestDto {

    @NotBlank(message = "O apelido do endereço é obrigatório")
    private String apelido;

    @NotNull(message = "O tipo de residência é obrigatório")
    private TipoResidenciaEnum tipoResidencia;

    @NotNull(message = "O tipo de logradouro é obrigatório")
    private TipoLogradouroEnum tipoLogradouro;

    @NotBlank(message = "O logradouro é obrigatório")
    private String logradouro;

    @NotBlank(message = "O número é obrigatório")
    private String numero;

    @NotBlank(message = "O bairro é obrigatório")
    private String bairro;

    @NotBlank(message = "O CEP é obrigatório")
    @Pattern(regexp = "^\\d{5}-?\\d{3}$", message = "O CEP digitado é inválido")
    private String cep;

    @NotBlank(message = "A cidade é obrigatória")
    private String cidade;

    @NotNull(message = "O estado é obrigatório")
    private EstadoEnum estado;

    @NotBlank(message = "O país é obrigatório")
    private String pais;

    @NotNull(message = "O tipo do endereço (RESIDENCIAL, COBRANCA ou ENTREGA) é obrigatório")
    private TipoEnderecoEnum tipoEndereco;

    private String observacoes;
}
