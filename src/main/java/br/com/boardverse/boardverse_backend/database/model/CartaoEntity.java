package br.com.boardverse.boardverse_backend.database.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cartao")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CartaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String numero;

    @Column(name = "nome_impresso", nullable = false)
    private String nomeImpresso;

    @Column(nullable = false)
    private String validade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bandeira_id", nullable = false)
    private BandeiraCartaoEntity bandeira;

    @Column(nullable = false)
    private boolean preferencial;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;
}
