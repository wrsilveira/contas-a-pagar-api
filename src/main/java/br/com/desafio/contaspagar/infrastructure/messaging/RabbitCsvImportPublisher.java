package br.com.desafio.contaspagar.infrastructure.messaging;

import br.com.desafio.contaspagar.application.port.CsvImportPublisher;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class RabbitCsvImportPublisher implements CsvImportPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public RabbitCsvImportPublisher(RabbitTemplate rabbitTemplate,
                                    @Value("${app.rabbit.import-exchange}") String exchange,
                                    @Value("${app.rabbit.import-routing-key}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    @Override
    public void publicar(UUID protocolo, String conteudoCsv) {
        rabbitTemplate.convertAndSend(exchange, routingKey, new CsvImportMessage(protocolo, conteudoCsv));
    }
}
