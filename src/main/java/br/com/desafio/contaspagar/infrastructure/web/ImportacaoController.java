package br.com.desafio.contaspagar.infrastructure.web;

import br.com.desafio.contaspagar.application.dto.ImportacaoResponse;
import br.com.desafio.contaspagar.application.service.ImportacaoCsvService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/importacoes")
@Tag(name = "Importação CSV")
public class ImportacaoController {

    private final ImportacaoCsvService importacaoCsvService;

    public ImportacaoController(ImportacaoCsvService importacaoCsvService) {
        this.importacaoCsvService = importacaoCsvService;
    }

    @PostMapping(value = "/csv", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Upload de CSV para importação assíncrona")
    public ImportacaoResponse importar(@RequestParam("arquivo") MultipartFile arquivo) throws IOException {
        return importacaoCsvService.iniciarImportacao(arquivo);
    }

    @GetMapping("/{protocolo}")
    @Operation(summary = "Consultar status da importação pelo protocolo")
    public ImportacaoResponse consultar(@PathVariable UUID protocolo) {
        return importacaoCsvService.consultar(protocolo);
    }
}
