package br.com.boardverse.boardverse_backend.database.model;

import br.com.boardverse.boardverse_backend.database.enums.TipoEnderecoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoLogradouroEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoResidenciaEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "endereco")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EnderecoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String apelido;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_residencia", nullable = false)
    private TipoResidenciaEnum tipoResidencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_logradouro", nullable = false)
    private TipoLogradouroEnum tipoLogradouro;

    @Column(nullable = false)
    private String logradouro;

    @Column(nullable = false)
    private String numero;

    @Column(nullable = false)
    private String bairro;

    @Column(nullable = false)
    private String cep;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cidade_id", nullable = false)
    private CidadeEntity cidade;

    @Column(nullable = false)
    private String pais;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_endereco", nullable = false)
    private TipoEnderecoEnum tipoEndereco;

    private String observacoes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;
}
