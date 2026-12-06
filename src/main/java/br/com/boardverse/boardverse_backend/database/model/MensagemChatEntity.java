package br.com.boardverse.boardverse_backend.database.model;

import java.time.LocalDateTime;

import br.com.boardverse.boardverse_backend.database.enums.PapelMensagemEnum;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "mensagem_chat")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class MensagemChatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private ClienteEntity cliente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private PapelMensagemEnum papel;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String conteudo;

    @Column(name = "modelo_ia", length = 120)
    private String modeloIa;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;
}
