package br.com.boardverse.boardverse_backend.dto.cliente;

import java.time.LocalDate;

import org.hibernate.validator.constraints.br.CPF;

import br.com.boardverse.boardverse_backend.database.enums.GeneroEnum;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteUpdateRequestDto {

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
}
