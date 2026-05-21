package br.com.desafio.contaspagar.infrastructure.persistence.jpa;

import br.com.desafio.contaspagar.infrastructure.persistence.entity.ImportacaoCsvErroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ImportacaoCsvErroJpaRepository extends JpaRepository<ImportacaoCsvErroEntity, Long> {

    List<ImportacaoCsvErroEntity> findByProtocoloOrderByNumeroLinha(UUID protocolo);
}
