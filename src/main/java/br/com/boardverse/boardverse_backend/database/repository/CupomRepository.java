package br.com.boardverse.boardverse_backend.database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.enums.TipoCupomEnum;
import br.com.boardverse.boardverse_backend.database.model.CupomEntity;

public interface CupomRepository extends JpaRepository<CupomEntity, Integer> {

    Optional<CupomEntity> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    List<CupomEntity> findByClienteIdOrderByCriadoEmDesc(Integer clienteId);

    List<CupomEntity> findByTipoCupom(TipoCupomEnum tipo);

    List<CupomEntity> findByPedidoOrigemId(Integer pedidoId);
}
