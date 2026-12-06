package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.boardverse.boardverse_backend.database.enums.TipoCupomEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cupom")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CupomEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String nome;

    @Column(unique = true)
    private String codigo;

    private BigDecimal valor;

    private BigDecimal valorMinimoPedido;

    private LocalDate validade;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cupom")
    private TipoCupomEnum tipoCupom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClienteEntity cliente;

    @Builder.Default
    private Boolean ativo = true;

    @Builder.Default
    private Boolean utilizado = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_origem_id")
    private PedidoEntity pedidoOrigem;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;
}
