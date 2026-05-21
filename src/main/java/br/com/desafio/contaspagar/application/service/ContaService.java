package br.com.desafio.contaspagar.application.service;

import br.com.desafio.contaspagar.application.dto.*;
import br.com.desafio.contaspagar.application.exception.NotFoundException;
import br.com.desafio.contaspagar.application.mapper.ContaMapper;
import br.com.desafio.contaspagar.domain.exception.DomainException;
import br.com.desafio.contaspagar.domain.model.Conta;
import br.com.desafio.contaspagar.domain.model.Fornecedor;
import br.com.desafio.contaspagar.domain.repository.ContaRepository;
import br.com.desafio.contaspagar.domain.repository.FornecedorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class ContaService {

    private final ContaRepository contaRepository;
    private final FornecedorService fornecedorService;
    private final FornecedorRepository fornecedorRepository;

    public ContaService(ContaRepository contaRepository,
                        FornecedorService fornecedorService,
                        FornecedorRepository fornecedorRepository) {
        this.contaRepository = contaRepository;
        this.fornecedorService = fornecedorService;
        this.fornecedorRepository = fornecedorRepository;
    }

    @Transactional
    public ContaResponse criar(ContaRequest request) {
        fornecedorService.validarExistencia(request.fornecedorId());
        Conta conta = Conta.criar(
                request.dataVencimento(),
                request.valor(),
                request.descricao(),
                request.fornecedorId()
        );
        return toResponse(contaRepository.salvar(conta));
    }

    @Transactional(readOnly = true)
    public ContaResponse buscar(UUID id) {
        Conta conta = contaRepository.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException("Conta não encontrada: " + id));
        return toResponse(conta);
    }

    @Transactional(readOnly = true)
    public PageResponse<ContaResponse> listar(LocalDate vencimentoDe, LocalDate vencimentoAte,
                                              String descricao, int page, int size) {
        ContaRepository.ContaPage resultado = contaRepository.listarComFiltros(
                vencimentoDe, vencimentoAte, descricao, page, size);

        var conteudo = resultado.conteudo().stream()
                .map(item -> ContaMapper.toResponse(item.conta(), item.fornecedorNome()))
                .toList();

        return PageResponse.of(conteudo, page, size, resultado.totalElementos());
    }

    @Transactional
    public ContaResponse atualizar(UUID id, ContaRequest request) {
        Conta conta = contaRepository.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException("Conta não encontrada: " + id));
        fornecedorService.validarExistencia(request.fornecedorId());
        conta.atualizar(request.dataVencimento(), request.valor(), request.descricao());
        return toResponse(contaRepository.salvar(conta));
    }

    @Transactional
    public ContaResponse alterarSituacao(UUID id, AlterarSituacaoRequest request) {
        Conta conta = contaRepository.buscarPorId(id)
                .orElseThrow(() -> new NotFoundException("Conta não encontrada: " + id));
        try {
            conta.alterarSituacao(request.situacao(), request.dataPagamento());
        } catch (DomainException ex) {
            throw new br.com.desafio.contaspagar.application.exception.BusinessException(ex.getMessage());
        }
        return toResponse(contaRepository.salvar(conta));
    }

    @Transactional
    public void excluir(UUID id) {
        if (contaRepository.buscarPorId(id).isEmpty()) {
            throw new NotFoundException("Conta não encontrada: " + id);
        }
        contaRepository.excluir(id);
    }

    @Transactional(readOnly = true)
    public RelatorioPagamentosResponse relatorioPagamentos(LocalDate dataInicio, LocalDate dataFim) {
        if (dataInicio == null || dataFim == null) {
            throw new br.com.desafio.contaspagar.application.exception.BusinessException(
                    "Período inicial e final são obrigatórios");
        }
        if (dataInicio.isAfter(dataFim)) {
            throw new br.com.desafio.contaspagar.application.exception.BusinessException(
                    "Data inicial não pode ser posterior à data final");
        }
        BigDecimal total = contaRepository.somarValorPagoPorPeriodo(dataInicio, dataFim);
        return new RelatorioPagamentosResponse(dataInicio, dataFim, total);
    }

    @Transactional
    public Conta criarContaImportacao(LocalDate dataVencimento, BigDecimal valor,
                                      String descricao, Long fornecedorId) {
        fornecedorService.validarExistencia(fornecedorId);
        Conta conta = Conta.criar(dataVencimento, valor, descricao, fornecedorId);
        return contaRepository.salvar(conta);
    }

    private ContaResponse toResponse(Conta conta) {
        String nomeFornecedor = fornecedorRepository.buscarPorId(conta.getFornecedorId())
                .map(Fornecedor::getNome)
                .orElse(null);
        return ContaMapper.toResponse(conta, nomeFornecedor);
    }
}
