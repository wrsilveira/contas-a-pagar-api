package br.com.desafio.contaspagar.infrastructure.persistence.jpa;

import br.com.desafio.contaspagar.domain.model.SituacaoConta;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ContaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ContaJpaRepository extends JpaRepository<ContaEntity, UUID> {

    @EntityGraph(attributePaths = "fornecedor")
    @Query(value = """
            SELECT c FROM ContaEntity c
            WHERE (:vencimentoDe IS NULL OR c.dataVencimento >= :vencimentoDe)
              AND (:vencimentoAte IS NULL OR c.dataVencimento <= :vencimentoAte)
              AND (:descricao IS NULL OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :descricao, '%')))
            """,
            countQuery = """
            SELECT COUNT(c) FROM ContaEntity c
            WHERE (:vencimentoDe IS NULL OR c.dataVencimento >= :vencimentoDe)
              AND (:vencimentoAte IS NULL OR c.dataVencimento <= :vencimentoAte)
              AND (:descricao IS NULL OR LOWER(c.descricao) LIKE LOWER(CONCAT('%', :descricao, '%')))
            """)
    Page<ContaEntity> buscarComFiltros(@Param("vencimentoDe") LocalDate vencimentoDe,
                                       @Param("vencimentoAte") LocalDate vencimentoAte,
                                       @Param("descricao") String descricao,
                                       Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(c.valor), 0) FROM ContaEntity c
            WHERE c.situacao = :situacao
              AND c.dataPagamento BETWEEN :inicio AND :fim
            """)
    BigDecimal somarValorPago(@Param("situacao") SituacaoConta situacao,
                              @Param("inicio") LocalDate inicio,
                              @Param("fim") LocalDate fim);

    @EntityGraph(attributePaths = "fornecedor")
    Optional<ContaEntity> findWithFornecedorById(UUID id);
}
