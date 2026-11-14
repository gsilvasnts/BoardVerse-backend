package br.com.boardverse.boardverse_backend.dto.cliente;

import java.time.LocalDate;
import java.util.List;

import br.com.boardverse.boardverse_backend.database.enums.GeneroEnum;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoResponseDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoResponseDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneResponseDto;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteResponseDto {
    private Integer id;
    private String codigo;
    private GeneroEnum genero;
    private String nome;
    private LocalDate dataNascimento;
    private String cpf;
    private String email;
    private Integer ranking;
    private Boolean ativo;
    private List<TelefoneResponseDto> telefones;
    private List<EnderecoResponseDto> enderecos;
    private List<CartaoResponseDto> cartoes;
}
