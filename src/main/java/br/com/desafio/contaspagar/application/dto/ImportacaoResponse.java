package br.com.desafio.contaspagar.application.dto;

import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ImportacaoResponse(
        UUID protocolo,
        String nomeArquivo,
        ImportacaoCsv.Status status,
        int totalLinhas,
        int linhasOk,
        int linhasErro,
        LocalDateTime criadoEm,
        LocalDateTime finalizadoEm,
        List<ImportacaoErroResponse> erros
) {
}
