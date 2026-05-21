package br.com.desafio.contaspagar.infrastructure.messaging;

import java.util.UUID;

public record CsvImportMessage(UUID protocolo, String conteudoCsv) {
}
