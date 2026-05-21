package br.com.desafio.contaspagar.domain.repository;

import br.com.desafio.contaspagar.domain.model.Conta;
import br.com.desafio.contaspagar.domain.model.SituacaoConta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface ContaRepository {

    Conta salvar(Conta conta);

    Optional<Conta> buscarPorId(UUID id);

    void excluir(UUID id);

    ContaPage listarComFiltros(LocalDate vencimentoDe, LocalDate vencimentoAte,
                               String descricao, int page, int size);

    BigDecimal somarValorPagoPorPeriodo(LocalDate dataInicio, LocalDate dataFim);

    record ContaPage(java.util.List<ContaListagem> conteudo, long totalElementos) {
    }

    record ContaListagem(Conta conta, String fornecedorNome) {
    }
}
