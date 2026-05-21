package br.com.desafio.contaspagar.infrastructure.persistence;

import br.com.desafio.contaspagar.domain.model.Conta;
import br.com.desafio.contaspagar.domain.model.SituacaoConta;
import br.com.desafio.contaspagar.domain.repository.ContaRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ContaEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.FornecedorEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.jpa.ContaJpaRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import br.com.desafio.contaspagar.infrastructure.persistence.jpa.FornecedorJpaRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.mapper.PersistenceMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ContaRepositoryImpl implements ContaRepository {

    private final ContaJpaRepository contaJpaRepository;
    private final FornecedorJpaRepository fornecedorJpaRepository;
    private final EntityManager entityManager;

    public ContaRepositoryImpl(ContaJpaRepository contaJpaRepository,
                               FornecedorJpaRepository fornecedorJpaRepository,
                               EntityManager entityManager) {
        this.contaJpaRepository = contaJpaRepository;
        this.fornecedorJpaRepository = fornecedorJpaRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Conta salvar(Conta conta) {
        FornecedorEntity fornecedor = fornecedorJpaRepository.findById(conta.getFornecedorId())
                .orElseThrow();

        ContaEntity entity;
        if (conta.getId() == null) {
            entity = new ContaEntity();
            entity.setFornecedor(fornecedor);
        } else {
            entity = contaJpaRepository.findWithFornecedorById(conta.getId()).orElseThrow();
        }
        PersistenceMapper.atualizarEntity(entity, conta, fornecedor);
        ContaEntity salva = contaJpaRepository.save(entity);
        return PersistenceMapper.toDomain(salva);
    }

    @Override
    public Optional<Conta> buscarPorId(UUID id) {
        return contaJpaRepository.findWithFornecedorById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public void excluir(UUID id) {
        contaJpaRepository.deleteById(id);
    }

    @Override
    public ContaPage listarComFiltros(LocalDate vencimentoDe, LocalDate vencimentoAte,
                                      String descricao, int page, int size) {
        String descricaoFiltro = (descricao == null || descricao.isBlank()) ? null : descricao.trim();
        // Build dynamic query with Criteria API to avoid evaluating LOWER(...) on the column when descricao is null
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<ContaEntity> cq = cb.createQuery(ContaEntity.class);
        Root<ContaEntity> root = cq.from(ContaEntity.class);

        Predicate predicate = cb.conjunction();
        if (vencimentoDe != null) {
            predicate = cb.and(predicate, cb.greaterThanOrEqualTo(root.get("dataVencimento"), vencimentoDe));
        }
        if (vencimentoAte != null) {
            predicate = cb.and(predicate, cb.lessThanOrEqualTo(root.get("dataVencimento"), vencimentoAte));
        }
        if (descricaoFiltro != null) {
            // apply case-insensitive search by lowercasing the parameter and the column
            predicate = cb.and(predicate, cb.like(cb.lower(root.get("descricao")), "%" + descricaoFiltro.toLowerCase() + "%"));
        }

        // fetch fornecedor to avoid N+1 when mapping to DTOs
        root.fetch("fornecedor");
        cq.select(root).where(predicate);

        TypedQuery<ContaEntity> query = entityManager.createQuery(cq);
        query.setFirstResult(page * size);
        query.setMaxResults(size);
        var content = query.getResultList();

        // total count
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<ContaEntity> countRoot = countQuery.from(ContaEntity.class);
        Predicate predicateCount = cb.conjunction();
        if (vencimentoDe != null) {
            predicateCount = cb.and(predicateCount, cb.greaterThanOrEqualTo(countRoot.get("dataVencimento"), vencimentoDe));
        }
        if (vencimentoAte != null) {
            predicateCount = cb.and(predicateCount, cb.lessThanOrEqualTo(countRoot.get("dataVencimento"), vencimentoAte));
        }
        if (descricaoFiltro != null) {
            predicateCount = cb.and(predicateCount, cb.like(cb.lower(countRoot.get("descricao")), "%" + descricaoFiltro.toLowerCase() + "%"));
        }
        countQuery.select(cb.count(countRoot)).where(predicateCount);
        Long total = entityManager.createQuery(countQuery).getSingleResult();

        Page<ContaEntity> resultado = new org.springframework.data.domain.PageImpl<>(content, PageRequest.of(page, size), total);

        var contas = resultado.getContent().stream()
                .map(e -> new ContaListagem(
                        PersistenceMapper.toDomain(e),
                        e.getFornecedor().getNome()))
                .toList();
        return new ContaPage(contas, resultado.getTotalElements());
    }

    @Override
    public BigDecimal somarValorPagoPorPeriodo(LocalDate dataInicio, LocalDate dataFim) {
        return contaJpaRepository.somarValorPago(SituacaoConta.PAGO, dataInicio, dataFim);
    }
}
