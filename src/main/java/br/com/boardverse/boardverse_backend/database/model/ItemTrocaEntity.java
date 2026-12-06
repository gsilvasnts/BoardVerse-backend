package br.com.boardverse.boardverse_backend.database.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "item_troca")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ItemTrocaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false)
    private SolicitacaoTrocaEntity solicitacao;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_pedido_id", nullable = false)
    private ItemPedidoEntity itemPedido;

    @Column(nullable = false)
    private Integer quantidade;
}
