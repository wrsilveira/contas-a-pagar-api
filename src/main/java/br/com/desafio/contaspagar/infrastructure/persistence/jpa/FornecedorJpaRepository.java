package br.com.desafio.contaspagar.infrastructure.persistence.jpa;

import br.com.desafio.contaspagar.infrastructure.persistence.entity.FornecedorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FornecedorJpaRepository extends JpaRepository<FornecedorEntity, Long> {
}
