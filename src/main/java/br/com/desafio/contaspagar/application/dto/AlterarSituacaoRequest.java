package br.com.desafio.contaspagar.application.dto;

import br.com.desafio.contaspagar.domain.model.SituacaoConta;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AlterarSituacaoRequest(
        @NotNull(message = "Situação é obrigatória")
        SituacaoConta situacao,
        LocalDate dataPagamento
) {
}
