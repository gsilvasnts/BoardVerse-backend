package br.com.boardverse.boardverse_backend.database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.boardverse.boardverse_backend.database.model.VersaoModeloEntity;

public interface VersaoModeloRepository extends JpaRepository<VersaoModeloEntity, Integer> {

    Optional<VersaoModeloEntity> findFirstByAtivaTrueOrderByNumeroDesc();

    List<VersaoModeloEntity> findByAtivaTrue();

    @Query("SELECT COALESCE(MAX(v.numero), 0) FROM VersaoModeloEntity v")
    Integer maiorNumero();
}
