package br.com.desafio.contaspagar.application.service;

import br.com.desafio.contaspagar.application.dto.ImportacaoErroResponse;
import br.com.desafio.contaspagar.application.dto.ImportacaoResponse;
import br.com.desafio.contaspagar.application.exception.NotFoundException;
import br.com.desafio.contaspagar.application.port.CsvImportPublisher;
import br.com.desafio.contaspagar.domain.model.ImportacaoCsv;
import br.com.desafio.contaspagar.domain.repository.ImportacaoCsvRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
public class ImportacaoCsvService {

    private final ImportacaoCsvRepository importacaoRepository;
    private final CsvImportPublisher csvImportPublisher;

    public ImportacaoCsvService(ImportacaoCsvRepository importacaoRepository,
                                CsvImportPublisher csvImportPublisher) {
        this.importacaoRepository = importacaoRepository;
        this.csvImportPublisher = csvImportPublisher;
    }

    @Transactional
    public ImportacaoResponse iniciarImportacao(MultipartFile arquivo) throws IOException {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new br.com.desafio.contaspagar.application.exception.BusinessException("Arquivo CSV é obrigatório");
        }

        ImportacaoCsv importacao = new ImportacaoCsv(arquivo.getOriginalFilename());
        importacaoRepository.salvar(importacao);

        String conteudo = new String(arquivo.getBytes(), StandardCharsets.UTF_8);
        csvImportPublisher.publicar(importacao.getProtocolo(), conteudo);

        return toResponse(importacao, List.of());
    }

    @Transactional(readOnly = true)
    public ImportacaoResponse consultar(UUID protocolo) {
        ImportacaoCsv importacao = importacaoRepository.buscarPorProtocolo(protocolo)
                .orElseThrow(() -> new NotFoundException("Importação não encontrada: " + protocolo));
        List<ImportacaoErroResponse> erros = importacaoRepository.listarErros(protocolo).stream()
                .map(e -> new ImportacaoErroResponse(e.numeroLinha(), e.mensagem()))
                .toList();
        return toResponse(importacao, erros);
    }

    private ImportacaoResponse toResponse(ImportacaoCsv importacao, List<ImportacaoErroResponse> erros) {
        return new ImportacaoResponse(
                importacao.getProtocolo(),
                importacao.getNomeArquivo(),
                importacao.getStatus(),
                importacao.getTotalLinhas(),
                importacao.getLinhasOk(),
                importacao.getLinhasErro(),
                importacao.getCriadoEm(),
                importacao.getFinalizadoEm(),
                erros
        );
    }
}
