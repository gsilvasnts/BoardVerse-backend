package br.com.boardverse.boardverse_backend.database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.NotificacaoEntity;

public interface NotificacaoRepository extends JpaRepository<NotificacaoEntity, Integer> {
    List<NotificacaoEntity> findByClienteIdOrderByCriadoEmDesc(Integer clienteId);

    Optional<NotificacaoEntity> findByIdAndClienteId(Integer id, Integer clienteId);
}
