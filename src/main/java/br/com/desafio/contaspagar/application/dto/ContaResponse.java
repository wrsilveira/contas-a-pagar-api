package br.com.desafio.contaspagar.application.dto;

import br.com.desafio.contaspagar.domain.model.SituacaoConta;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContaResponse(
        UUID id,
        LocalDate dataVencimento,
        LocalDate dataPagamento,
        BigDecimal valor,
        String descricao,
        SituacaoConta situacao,
        Long fornecedorId,
        String fornecedorNome
) {
}
