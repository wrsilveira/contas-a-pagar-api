package br.com.desafio.contaspagar.application.port;

import java.util.UUID;

public interface CsvImportPublisher {

    void publicar(UUID protocolo, String conteudoCsv);
}
