package br.com.desafio.contaspagar.application.service;

import br.com.desafio.contaspagar.domain.exception.DomainException;
import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;
import br.com.desafio.contaspagar.domain.repository.ImportacaoCsvRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
public class CsvImportProcessor {

    private static final String HEADER = "data_vencimento;valor;descricao;fornecedor_id";

    private final ImportacaoCsvRepository importacaoRepository;
    private final ContaService contaService;

    public CsvImportProcessor(ImportacaoCsvRepository importacaoRepository, ContaService contaService) {
        this.importacaoRepository = importacaoRepository;
        this.contaService = contaService;
    }

    @Transactional
    public void processar(UUID protocolo, String conteudoCsv) {
        ImportacaoCsv importacao = importacaoRepository.buscarPorProtocolo(protocolo)
                .orElseThrow(() -> new IllegalStateException("Importação não encontrada: " + protocolo));

        List<String> linhas = Arrays.stream(conteudoCsv.split("\\R"))
                .map(String::trim)
                .filter(l -> !l.isBlank())
                .toList();

        if (linhas.isEmpty()) {
            importacao.marcarFalha();
            importacaoRepository.salvar(importacao);
            return;
        }

        int inicio = linhas.get(0).equalsIgnoreCase(HEADER) ? 1 : 0;
        importacao.iniciarProcessamento(linhas.size() - inicio);
        importacaoRepository.salvar(importacao);

        for (int i = inicio; i < linhas.size(); i++) {
            int numeroLinha = i + 1;
            try {
                processarLinha(linhas.get(i));
                importacao.registrarSucesso();
            } catch (Exception ex) {
                String mensagem = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
                importacao.registrarErro();
                importacaoRepository.registrarErro(protocolo, numeroLinha, mensagem);
            }
            importacaoRepository.salvar(importacao);
        }

        importacao.finalizar();
        importacaoRepository.salvar(importacao);
    }

    @Transactional
    public void marcarFalha(UUID protocolo, String mensagem) {
        importacaoRepository.buscarPorProtocolo(protocolo).ifPresent(importacao -> {
            importacao.marcarFalha();
            importacaoRepository.salvar(importacao);
            importacaoRepository.registrarErro(protocolo, 0, mensagem);
        });
    }

    private void processarLinha(String linha) {
        String[] campos = linha.split(";", -1);
        if (campos.length != 4) {
            throw new IllegalArgumentException(
                    "Linha inválida. Esperado: data_vencimento;valor;descricao;fornecedor_id");
        }

        LocalDate dataVencimento = LocalDate.parse(campos[0].trim());
        BigDecimal valor = new BigDecimal(campos[1].trim().replace(",", "."));
        String descricao = campos[2].trim();
        Long fornecedorId = Long.parseLong(campos[3].trim());

        try {
            contaService.criarContaImportacao(dataVencimento, valor, descricao, fornecedorId);
        } catch (DateTimeParseException | NumberFormatException ex) {
            throw new IllegalArgumentException("Formato de dados inválido: " + ex.getMessage());
        } catch (DomainException ex) {
            throw ex;
        }
    }
}
