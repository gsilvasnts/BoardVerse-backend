package br.com.boardverse.boardverse_backend.database.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.boardverse.boardverse_backend.database.model.CarrinhoEntity;

public interface CarrinhoRepository extends JpaRepository<CarrinhoEntity, Integer> {

    Optional<CarrinhoEntity> findByClienteId(Integer clienteId);

    List<CarrinhoEntity> findByReservadoAteBefore(LocalDateTime limite);

    @Query("""
            SELECT c FROM CarrinhoEntity c
            WHERE c.reservadoAte IS NOT NULL
              AND c.reservadoAte <= :limite
              AND (c.avisoExpiracaoEnviado IS NULL OR c.avisoExpiracaoEnviado = false)
            """)
    List<CarrinhoEntity> findParaAvisoDeExpiracao(@Param("limite") LocalDateTime limite);
}
