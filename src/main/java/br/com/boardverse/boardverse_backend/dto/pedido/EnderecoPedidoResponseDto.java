package br.com.boardverse.boardverse_backend.dto.pedido;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoLogradouroEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoResidenciaEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EnderecoPedidoResponseDto {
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
    private String observacoes;
}
