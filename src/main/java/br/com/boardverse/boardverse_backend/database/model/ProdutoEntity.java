package br.com.boardverse.boardverse_backend.database.model;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "produto")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ProdutoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false, length = 2000)
    private String descricao;

    @Column(nullable = false)
    private BigDecimal preco;

    @Column(name = "ano_lancamento", nullable = false)
    private Integer anoLancamento;

    @Column(nullable = false)
    private String edicao;

    @Column(nullable = false)
    private String marca;

    @ManyToMany
    @JoinTable(name = "produto_categoria",
            joinColumns = @JoinColumn(name = "produto_id"),
            inverseJoinColumns = @JoinColumn(name = "categoria_id"))
    @Builder.Default
    private Set<CategoriaEntity> categorias = new HashSet<>();

    @Column(name = "min_jogadores", nullable = false)
    private Integer minJogadores;

    @Column(name = "max_jogadores", nullable = false)
    private Integer maxJogadores;

    @Column(name = "faixa_etaria", nullable = false)
    private Integer faixaEtaria;

    @Column(name = "min_tempo", nullable = false)
    private Integer minTempo;

    @Column(name = "max_tempo", nullable = false)
    private Integer maxTempo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "grupo_precificacao_id", nullable = false)
    private GrupoPrecificacaoEntity grupoPrecificacao;

    @Column(nullable = false)
    @Builder.Default
    private Boolean ativo = true;

    /** Justificativa da última ativação/inativação (RN0015/RN0017). */
    @Column(name = "motivo_status", length = 500)
    private String motivoStatus;

    @OneToMany(mappedBy = "produto")
    @Builder.Default
    private Set<ItemPedidoEntity> itens = new HashSet<>();
}
