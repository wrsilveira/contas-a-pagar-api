package br.com.desafio.contaspagar.infrastructure.persistence;

import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;
import br.com.desafio.contaspagar.domain.repository.ImportacaoCsvRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ImportacaoCsvEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ImportacaoCsvErroEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.jpa.ImportacaoCsvErroJpaRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.jpa.ImportacaoCsvJpaRepository;
import br.com.desafio.contaspagar.infrastructure.persistence.mapper.PersistenceMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ImportacaoCsvRepositoryImpl implements ImportacaoCsvRepository {

    private final ImportacaoCsvJpaRepository importacaoJpaRepository;
    private final ImportacaoCsvErroJpaRepository erroJpaRepository;

    public ImportacaoCsvRepositoryImpl(ImportacaoCsvJpaRepository importacaoJpaRepository,
                                       ImportacaoCsvErroJpaRepository erroJpaRepository) {
        this.importacaoJpaRepository = importacaoJpaRepository;
        this.erroJpaRepository = erroJpaRepository;
    }

    @Override
    public ImportacaoCsv salvar(ImportacaoCsv importacao) {
        ImportacaoCsvEntity entity = importacaoJpaRepository.findById(importacao.getProtocolo())
                .orElseGet(() -> PersistenceMapper.toEntity(importacao));
        PersistenceMapper.atualizarImportacaoEntity(entity, importacao);
        if (entity.getProtocolo() == null) {
            entity.setProtocolo(importacao.getProtocolo());
        }
        if (entity.getCriadoEm() == null) {
            entity.setCriadoEm(importacao.getCriadoEm());
        }
        if (entity.getNomeArquivo() == null) {
            entity.setNomeArquivo(importacao.getNomeArquivo());
        }
        return PersistenceMapper.toDomain(importacaoJpaRepository.save(entity));
    }

    @Override
    public Optional<ImportacaoCsv> buscarPorProtocolo(UUID protocolo) {
        return importacaoJpaRepository.findById(protocolo).map(PersistenceMapper::toDomain);
    }

    @Override
    public void registrarErro(UUID protocolo, int numeroLinha, String mensagem) {
        erroJpaRepository.save(new ImportacaoCsvErroEntity(protocolo, numeroLinha, mensagem));
    }

    @Override
    public List<ImportacaoErro> listarErros(UUID protocolo) {
        return erroJpaRepository.findByProtocoloOrderByNumeroLinha(protocolo).stream()
                .map(e -> new ImportacaoErro(e.getNumeroLinha(), e.getMensagem()))
                .toList();
    }
}
