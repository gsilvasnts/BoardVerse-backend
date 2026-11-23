package br.com.boardverse.boardverse_backend.database.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.MensagemChatEntity;

public interface MensagemChatRepository extends JpaRepository<MensagemChatEntity, Integer> {

    List<MensagemChatEntity> findByClienteIdOrderByIdAsc(Integer clienteId);

    List<MensagemChatEntity> findByClienteIdAndCriadoEmAfterOrderByIdDesc(Integer clienteId, LocalDateTime desde,
            Pageable limite);
}
