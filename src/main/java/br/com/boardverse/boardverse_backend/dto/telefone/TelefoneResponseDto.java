package br.com.boardverse.boardverse_backend.dto.telefone;

import br.com.boardverse.boardverse_backend.database.enums.TipoTelefoneEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TelefoneResponseDto {
    private Integer id;
    private TipoTelefoneEnum tipo;
    private String ddd;
    private String numero;
}
