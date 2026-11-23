package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.enums.StatusPedidoEnum;
import br.com.boardverse.boardverse_backend.database.model.SolicitacaoTrocaEntity;

public interface SolicitacaoTrocaRepository extends JpaRepository<SolicitacaoTrocaEntity, Integer> {

    List<SolicitacaoTrocaEntity> findByStatusOrderByCriadoEmAsc(StatusPedidoEnum status);

    List<SolicitacaoTrocaEntity> findAllByOrderByCriadoEmDesc();

    List<SolicitacaoTrocaEntity> findByPedidoClienteIdOrderByCriadoEmDesc(Integer clienteId);

    List<SolicitacaoTrocaEntity> findByPedidoIdAndStatusIn(Integer pedidoId, Collection<StatusPedidoEnum> status);
}
