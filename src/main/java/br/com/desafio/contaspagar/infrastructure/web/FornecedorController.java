package br.com.desafio.contaspagar.infrastructure.web;

import br.com.desafio.contaspagar.application.dto.FornecedorRequest;
import br.com.desafio.contaspagar.application.dto.FornecedorResponse;
import br.com.desafio.contaspagar.application.service.FornecedorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/fornecedores")
@Tag(name = "Fornecedores")
public class FornecedorController {

    private final FornecedorService fornecedorService;

    public FornecedorController(FornecedorService fornecedorService) {
        this.fornecedorService = fornecedorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Criar fornecedor")
    public FornecedorResponse criar(@Valid @RequestBody FornecedorRequest request) {
        return fornecedorService.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar fornecedor por ID")
    public FornecedorResponse buscar(@PathVariable Long id) {
        return fornecedorService.buscar(id);
    }

    @GetMapping
    @Operation(summary = "Listar fornecedores")
    public List<FornecedorResponse> listar() {
        return fornecedorService.listar();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar fornecedor")
    public FornecedorResponse atualizar(@PathVariable Long id, @Valid @RequestBody FornecedorRequest request) {
        return fornecedorService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Excluir fornecedor")
    public void excluir(@PathVariable Long id) {
        fornecedorService.excluir(id);
    }
}
