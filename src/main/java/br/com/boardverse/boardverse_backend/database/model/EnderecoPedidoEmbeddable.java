package br.com.boardverse.boardverse_backend.database.model;

import br.com.boardverse.boardverse_backend.database.enums.EstadoEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoLogradouroEnum;
import br.com.boardverse.boardverse_backend.database.enums.TipoResidenciaEnum;
import jakarta.persistence.*;
import lombok.*;

@Embeddable
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EnderecoPedidoEmbeddable {

    @Column(name = "entrega_apelido")
    private String apelido;

    @Enumerated(EnumType.STRING)
    @Column(name = "entrega_tipo_residencia")
    private TipoResidenciaEnum tipoResidencia;

    @Enumerated(EnumType.STRING)
    @Column(name = "entrega_tipo_logradouro")
    private TipoLogradouroEnum tipoLogradouro;

    @Column(name = "entrega_logradouro")
    private String logradouro;

    @Column(name = "entrega_numero")
    private String numero;

    @Column(name = "entrega_bairro")
    private String bairro;

    @Column(name = "entrega_cep")
    private String cep;

    @Column(name = "entrega_cidade")
    private String cidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "entrega_estado")
    private EstadoEnum estado;

    @Column(name = "entrega_pais")
    private String pais;

    @Column(name = "entrega_observacoes")
    private String observacoes;

    public static EnderecoPedidoEmbeddable de(EnderecoEntity e) {
        return EnderecoPedidoEmbeddable.builder()
                .apelido(e.getApelido())
                .tipoResidencia(e.getTipoResidencia())
                .tipoLogradouro(e.getTipoLogradouro())
                .logradouro(e.getLogradouro())
                .numero(e.getNumero())
                .bairro(e.getBairro())
                .cep(e.getCep())
                .cidade(e.getCidade().getNome())
                .estado(e.getCidade().getEstado())
                .pais(e.getPais())
                .observacoes(e.getObservacoes())
                .build();
    }
}
