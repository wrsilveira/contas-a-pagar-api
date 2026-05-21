package br.com.desafio.contaspagar.infrastructure.messaging;

import br.com.desafio.contaspagar.application.service.CsvImportProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CsvImportConsumer {

    private static final Logger log = LoggerFactory.getLogger(CsvImportConsumer.class);

    private final CsvImportProcessor processor;

    public CsvImportConsumer(CsvImportProcessor processor) {
        this.processor = processor;
    }

    @RabbitListener(queues = "${app.rabbit.import-queue}")
    public void consumir(CsvImportMessage message) {
        log.info("Processando importação CSV protocolo={}", message.protocolo());
        try {
            processor.processar(message.protocolo(), message.conteudoCsv());
        } catch (Exception ex) {
            log.error("Falha ao processar importação {}", message.protocolo(), ex);
            processor.marcarFalha(message.protocolo(), ex.getMessage());
        }
    }
}
