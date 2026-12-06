package br.com.boardverse.boardverse_backend.database.model;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "carrinho")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class CarrinhoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cliente_id", nullable = false, unique = true)
    private ClienteEntity cliente;

    @OneToMany(mappedBy = "carrinho", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ItemCarrinhoEntity> itens = new HashSet<>();

    @Builder.Default
    private boolean status = true;

    private LocalDateTime createdAt;

    @Column(name = "reservado_ate")
    private LocalDateTime reservadoAte;

    @Column(name = "aviso_expiracao_enviado")
    private Boolean avisoExpiracaoEnviado;
}
