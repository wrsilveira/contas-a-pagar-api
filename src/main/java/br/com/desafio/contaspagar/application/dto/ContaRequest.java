package br.com.desafio.contaspagar.application.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ContaRequest(
        @NotNull(message = "Data de vencimento é obrigatória")
        LocalDate dataVencimento,
        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", message = "Valor deve ser maior que zero")
        BigDecimal valor,
        @NotBlank(message = "Descrição é obrigatória")
        String descricao,
        @NotNull(message = "Fornecedor é obrigatório")
        Long fornecedorId
) {
}
