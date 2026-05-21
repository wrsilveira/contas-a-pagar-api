package br.com.desafio.contaspagar.domain.repository;

import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;

import java.util.Optional;
import java.util.UUID;

public interface ImportacaoCsvRepository {

    ImportacaoCsv salvar(ImportacaoCsv importacao);

    Optional<ImportacaoCsv> buscarPorProtocolo(UUID protocolo);

    void registrarErro(UUID protocolo, int numeroLinha, String mensagem);

    java.util.List<ImportacaoErro> listarErros(UUID protocolo);

    record ImportacaoErro(int numeroLinha, String mensagem) {
    }
}
