package br.com.desafio.contaspagar.infrastructure.persistence;

import br.com.desafio.contaspagar.domain.model.Fornecedor;
import br.com.desafio.contaspagar.domain.repository.FornecedorRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.FornecedorEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.jpa.FornecedorJpaRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.mapper.PersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class FornecedorRepositoryImpl implements FornecedorRepository {

    private final FornecedorJpaRepository jpaRepository;

    public FornecedorRepositoryImpl(FornecedorJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Fornecedor salvar(Fornecedor fornecedor) {
        FornecedorEntity entity;
        if (fornecedor.getId() == null) {
            entity = PersistenceMapper.toEntity(fornecedor);
        } else {
            entity = jpaRepository.findById(fornecedor.getId())
                    .orElseThrow();
            entity.setNome(fornecedor.getNome());
        }
        return PersistenceMapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Fornecedor> buscarPorId(Long id) {
        return jpaRepository.findById(id).map(PersistenceMapper::toDomain);
    }

    @Override
    public List<Fornecedor> listarTodos() {
        return jpaRepository.findAll().stream().map(PersistenceMapper::toDomain).toList();
    }

    @Override
    public void excluir(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existePorId(Long id) {
        return jpaRepository.existsById(id);
    }
}
