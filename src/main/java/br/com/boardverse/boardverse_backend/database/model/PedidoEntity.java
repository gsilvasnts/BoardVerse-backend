package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "pedido")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id")
    private ClienteEntity cliente;

    @Embedded
    private EnderecoPedidoEmbeddable enderecoEntrega;

    private BigDecimal subtotal;

    @Column(name = "custo_envio")
    private BigDecimal custoEnvio;

    @Column(name = "valor_cupons")
    private BigDecimal valorCupons;

    private BigDecimal total;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<PagamentoEntity> pagamentos = new HashSet<>();

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ItemPedidoEntity> itens = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "pedido_cupom",
            joinColumns = @JoinColumn(name = "pedido_id"),
            inverseJoinColumns = @JoinColumn(name = "cupom_id"))
    @Builder.Default
    private Set<CupomEntity> cupons = new HashSet<>();

    @Enumerated(EnumType.STRING)
    private StatusPedidoEnum status;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
