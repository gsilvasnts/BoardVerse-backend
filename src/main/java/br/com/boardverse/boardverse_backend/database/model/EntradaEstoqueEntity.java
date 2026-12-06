package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.boardverse.boardverse_backend.database.enums.TipoEntradaEstoqueEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "entrada_estoque")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class EntradaEstoqueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produto_id", nullable = false)
    private ProdutoEntity produto;

    @Column(nullable = false)
    private Integer quantidade;

    @Column(name = "custo_unitario", nullable = false)
    private BigDecimal custoUnitario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fornecedor_id")
    private FornecedorEntity fornecedor;

    @Column(name = "data_entrada", nullable = false)
    private LocalDate dataEntrada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoEntradaEstoqueEnum tipo;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;
}
