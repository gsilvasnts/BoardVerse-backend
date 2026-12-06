package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "estoque")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EstoqueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false, unique = true)
    private ProdutoEntity produto;

    @Column(name = "quantidade_disponivel", nullable = false)
    @Builder.Default
    private Integer quantidadeDisponivel = 0;

    @Column(name = "quantidade_reservada", nullable = false)
    @Builder.Default
    private Integer quantidadeReservada = 0;

    @Column(name = "maior_custo", nullable = false)
    @Builder.Default
    private BigDecimal maiorCusto = BigDecimal.ZERO;

    @Version
    private Long versao;

    public int getSaldoLivre() {
        return quantidadeDisponivel - quantidadeReservada;
    }
}
