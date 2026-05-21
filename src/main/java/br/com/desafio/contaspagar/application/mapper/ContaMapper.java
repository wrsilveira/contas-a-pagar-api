package br.com.desafio.contaspagar.application.mapper;

import br.com.desafio.contaspagar.application.dto.ContaResponse;
import br.com.desafio.contaspagar.domain.model.Conta;

public final class ContaMapper {

    private ContaMapper() {
    }

    public static ContaResponse toResponse(Conta conta, String fornecedorNome) {
        return new ContaResponse(
                conta.getId(),
                conta.getDataVencimento(),
                conta.getDataPagamento(),
                conta.getValor(),
                conta.getDescricao(),
                conta.getSituacao(),
                conta.getFornecedorId(),
                fornecedorNome
        );
    }
}
