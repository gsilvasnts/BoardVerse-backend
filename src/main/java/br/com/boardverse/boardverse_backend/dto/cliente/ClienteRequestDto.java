package br.com.boardverse.boardverse_backend.dto.cliente;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.validator.constraints.br.CPF;

import br.com.boardverse.boardverse_backend.database.enums.GeneroEnum;
import br.com.boardverse.boardverse_backend.dto.cartao.CartaoRequestDto;
import br.com.boardverse.boardverse_backend.dto.endereco.EnderecoRequestDto;
import br.com.boardverse.boardverse_backend.dto.telefone.TelefoneRequestDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "senha", "confirmarSenha" })
@Builder
public class ClienteRequestDto {

    @NotNull(message = "O gênero é obrigatório")
    private GeneroEnum genero;

    @NotBlank(message = "O nome é obrigatório")
    private String nome;

    @NotNull(message = "A data de nascimento é obrigatória")
    @Past(message = "A data de nascimento deve ser no passado")
    private LocalDate dataNascimento;

    @NotBlank(message = "O CPF é obrigatório")
    @CPF(message = "O CPF digitado é inválido")
    private String cpf;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "O e-mail digitado é inválido")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$", message = "A senha deve ter pelo menos 8 caracteres, uma letra maiúscula, uma letra minúscula e um caractere especial")
    private String senha;

    @NotBlank(message = "A confirmação de senha é obrigatória")
    private String confirmarSenha;

    @NotEmpty(message = "Informe ao menos um telefone")
    @Valid
    private List<TelefoneRequestDto> telefones;

    @NotEmpty(message = "Informe ao menos um endereço de cobrança, um de entrega e o endereço residencial")
    @Valid
    private List<EnderecoRequestDto> enderecos;

    @Valid
    private List<CartaoRequestDto> cartoes;
}
