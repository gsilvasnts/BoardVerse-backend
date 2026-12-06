package br.com.boardverse.boardverse_backend.database.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "item_carrinho")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ItemCarrinhoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "carrinho_id", nullable = false)
    private CarrinhoEntity carrinho;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    @Column(nullable = false)
    private Integer quantidade;

    @Builder.Default
    private Boolean expirado = false;

    public boolean isExpirado() {
        return Boolean.TRUE.equals(expirado);
    }
}
