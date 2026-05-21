package br.com.desafio.contaspagar.application.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RelatorioPagamentosResponse(
        LocalDate dataInicio,
        LocalDate dataFim,
        BigDecimal valorTotalPago
) {
}
