package br.com.desafio.contaspagar.infrastructure.persistence.mapper;

import br.com.desafio.contaspagar.domain.model.Conta;
import br.com.desafio.contaspagar.domain.model.Fornecedor;
import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ContaEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.FornecedorEntity;
import br.com.desafio.contaspagar.infrastructure.persistence.entity.ImportacaoCsvEntity;

public final class PersistenceMapper {

    private PersistenceMapper() {
    }

    public static Fornecedor toDomain(FornecedorEntity entity) {
        return new Fornecedor(entity.getId(), entity.getNome());
    }

    public static FornecedorEntity toEntity(Fornecedor domain) {
        FornecedorEntity entity = new FornecedorEntity(domain.getNome());
        return entity;
    }

    public static Conta toDomain(ContaEntity entity) {
        return Conta.reconstituir(
                entity.getId(),
                entity.getDataVencimento(),
                entity.getDataPagamento(),
                entity.getValor(),
                entity.getDescricao(),
                entity.getSituacao(),
                entity.getFornecedor().getId()
        );
    }

    public static void atualizarEntity(ContaEntity entity, Conta domain, FornecedorEntity fornecedor) {
        entity.setDataVencimento(domain.getDataVencimento());
        entity.setDataPagamento(domain.getDataPagamento());
        entity.setValor(domain.getValor());
        entity.setDescricao(domain.getDescricao());
        entity.setSituacao(domain.getSituacao());
        entity.setFornecedor(fornecedor);
    }

    public static ImportacaoCsv toDomain(ImportacaoCsvEntity entity) {
        return new ImportacaoCsv(
                entity.getProtocolo(),
                entity.getNomeArquivo(),
                entity.getStatus(),
                entity.getTotalLinhas(),
                entity.getLinhasOk(),
                entity.getLinhasErro(),
                entity.getCriadoEm(),
                entity.getFinalizadoEm()
        );
    }

    public static ImportacaoCsvEntity toEntity(ImportacaoCsv domain) {
        ImportacaoCsvEntity entity = new ImportacaoCsvEntity();
        entity.setProtocolo(domain.getProtocolo());
        entity.setNomeArquivo(domain.getNomeArquivo());
        entity.setStatus(domain.getStatus());
        entity.setTotalLinhas(domain.getTotalLinhas());
        entity.setLinhasOk(domain.getLinhasOk());
        entity.setLinhasErro(domain.getLinhasErro());
        entity.setCriadoEm(domain.getCriadoEm());
        entity.setFinalizadoEm(domain.getFinalizadoEm());
        return entity;
    }

    public static void atualizarImportacaoEntity(ImportacaoCsvEntity entity, ImportacaoCsv domain) {
        entity.setStatus(domain.getStatus());
        entity.setTotalLinhas(domain.getTotalLinhas());
        entity.setLinhasOk(domain.getLinhasOk());
        entity.setLinhasErro(domain.getLinhasErro());
        entity.setFinalizadoEm(domain.getFinalizadoEm());
    }
}
