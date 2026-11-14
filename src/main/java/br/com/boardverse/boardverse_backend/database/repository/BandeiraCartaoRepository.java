package br.com.boardverse.boardverse_backend.database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.boardverse.boardverse_backend.database.model.BandeiraCartaoEntity;

public interface BandeiraCartaoRepository extends JpaRepository<BandeiraCartaoEntity, Integer> {
    Optional<BandeiraCartaoEntity> findByNomeIgnoreCase(String nome);
}
