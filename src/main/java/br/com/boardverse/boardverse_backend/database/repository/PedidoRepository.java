package br.com.boardverse.boardverse_backend.database.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.PedidoEntity;

public interface PedidoRepository extends JpaRepository<PedidoEntity, Integer> {

    List<PedidoEntity> findByClienteIdOrderByCriadoEmDesc(Integer clienteId);

    List<PedidoEntity> findByStatusOrderByCriadoEmAsc(StatusPedidoEnum status);

    List<PedidoEntity> findAllByOrderByCriadoEmDesc();

    List<PedidoEntity> findByStatusInOrderByCriadoEmAsc(Collection<StatusPedidoEnum> status);

    long countByStatusInAndAtualizadoEmAfter(Collection<StatusPedidoEnum> status, LocalDateTime instante);
}
