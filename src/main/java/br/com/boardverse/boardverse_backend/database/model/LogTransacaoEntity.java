package br.com.boardverse.boardverse_backend.database.model;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "log_transacao", indexes = {
        @Index(name = "idx_log_transacao_entidade", columnList = "entidade, entidade_id"),
        @Index(name = "idx_log_transacao_data_hora", columnList = "data_hora") })
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class LogTransacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "usuario", nullable = false, length = 100)
    private String usuario;

    @Column(name = "operacao", nullable = false, length = 20)
    private String operacao;

    @Column(name = "entidade", nullable = false, length = 100)
    private String entidade;

    @Column(name = "entidade_id", length = 50)
    private String entidadeId;

    @Column(name = "campos_alterados", columnDefinition = "TEXT")
    private String camposAlterados;

    @Column(name = "dados_anteriores", columnDefinition = "TEXT")
    private String dadosAnteriores;

    @Column(name = "dados_novos", columnDefinition = "TEXT")
    private String dadosNovos;
}
