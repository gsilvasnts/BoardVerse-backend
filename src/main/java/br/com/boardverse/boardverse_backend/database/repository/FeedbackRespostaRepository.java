package br.com.boardverse.boardverse_backend.database.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.FeedbackRespostaEntity;

public interface FeedbackRespostaRepository extends JpaRepository<FeedbackRespostaEntity, Integer> {

    Optional<FeedbackRespostaEntity> findByMensagemId(Integer mensagemId);

    long countByAtualizadoEmAfter(LocalDateTime instante);
}
