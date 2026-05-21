package br.com.desafio.contaspagar.infrastructure.web;

import br.com.desafio.contaspagar.application.dto.*;
import br.com.desafio.contaspagar.application.service.ContaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/contas")
@Tag(name = "Contas")
public class ContaController {

    private final ContaService contaService;

    public ContaController(ContaService contaService) {
        this.contaService = contaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar conta")
    public ContaResponse criar(@Valid @RequestBody ContaRequest request) {
        return contaService.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta por ID")
    public ContaResponse buscar(@PathVariable UUID id) {
        return contaService.buscar(id);
    }

    @GetMapping
    @Operation(summary = "Listar contas com filtros e paginação")
    public PageResponse<ContaResponse> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimentoDe,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate vencimentoAte,
            @RequestParam(required = false) String descricao,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return contaService.listar(vencimentoDe, vencimentoAte, descricao, page, size);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar conta")
    public ContaResponse atualizar(@PathVariable UUID id, @Valid @RequestBody ContaRequest request) {
        return contaService.atualizar(id, request);
    }

    @PatchMapping("/{id}/situacao")
    @Operation(summary = "Alterar situação da conta")
    public ContaResponse alterarSituacao(@PathVariable UUID id,
                                         @Valid @RequestBody AlterarSituacaoRequest request) {
        return contaService.alterarSituacao(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir conta")
    public void excluir(@PathVariable UUID id) {
        contaService.excluir(id);
    }

    @GetMapping("/relatorio/pagamentos")
    @Operation(summary = "Relatório de valor total pago por período")
    public RelatorioPagamentosResponse relatorioPagamentos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim) {
        return contaService.relatorioPagamentos(dataInicio, dataFim);
    }
}
