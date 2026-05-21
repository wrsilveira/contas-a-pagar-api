package br.com.desafio.contaspagar.infrastructure.persistence.jpa;

import br.com.desafio.contaspagar.infrastructure.persistence.entity.ImportacaoCsvEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ImportacaoCsvJpaRepository extends JpaRepository<ImportacaoCsvEntity, UUID> {
}
