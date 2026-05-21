package br.com.desafio.contaspagar.application.dto;

import jakarta.validation.constraints.NotBlank;

public record FornecedorRequest(
        @NotBlank(message = "Nome é obrigatório")
        String nome
) {
}
