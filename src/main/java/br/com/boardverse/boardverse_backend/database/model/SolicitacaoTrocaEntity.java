package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "solicitacao_troca")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class SolicitacaoTrocaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoEntity pedido;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusPedidoEnum status;

    @Column(length = 500)
    private String motivo;

    @Column(name = "troca_total", nullable = false, columnDefinition = "boolean default true")
    @Builder.Default
    private Boolean trocaTotal = true;

    @OneToMany(mappedBy = "solicitacao", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ItemTrocaEntity> itens = new HashSet<>();

    @Column(name = "valor_total", nullable = false)
    private BigDecimal valorTotal;

    @Column(name = "retornou_estoque")
    private Boolean retornouEstoque;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupom_gerado_id")
    private CupomEntity cupomGerado;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
