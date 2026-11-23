package br.com.boardverse.boardverse_backend.database.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "fornecedor")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class FornecedorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(unique = true)
    private String cnpj;

    @Column(nullable = false, columnDefinition = "boolean default true")
    @Builder.Default
    private Boolean ativo = true;

    @Column(name = "motivo_status", length = 500)
    private String motivoStatus;
}
