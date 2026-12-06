package br.com.boardverse.boardverse_backend.database.model;

import java.time.LocalDateTime;

import br.com.boardverse.boardverse_backend.database.enums.AvaliacaoRespostaEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "feedback_resposta")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class FeedbackRespostaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mensagem_id", nullable = false, unique = true)
    private MensagemChatEntity mensagem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private AvaliacaoRespostaEnum avaliacao;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;
}
