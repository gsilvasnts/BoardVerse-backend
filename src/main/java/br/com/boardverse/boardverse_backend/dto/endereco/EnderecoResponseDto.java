package br.com.boardverse.boardverse_backend.dto.endereco;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoEnderecoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoLogradouroEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoResidenciaEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnderecoResponseDto {
    private Integer id;
    private String apelido;
    private TipoResidenciaEnum tipoResidencia;
    private TipoLogradouroEnum tipoLogradouro;
    private String logradouro;
    private String numero;
    private String bairro;
    private String cep;
    private String cidade;
    private EstadoEnum estado;
    private String pais;
    private TipoEnderecoEnum tipoEndereco;
    private String observacoes;
}
