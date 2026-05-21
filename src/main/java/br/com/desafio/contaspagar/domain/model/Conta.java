package br.com.desafio.contaspagar.domain.model;

import br.com.desafio.contaspagar.domain.exception.DomainException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Conta {

    private UUID id;
    private LocalDate dataVencimento;
    private LocalDate dataPagamento;
    private BigDecimal valor;
    private String descricao;
    private SituacaoConta situacao;
    private Long fornecedorId;

    protected Conta() {
    }

    private Conta(UUID id, LocalDate dataVencimento, LocalDate dataPagamento,
                  BigDecimal valor, String descricao, SituacaoConta situacao, Long fornecedorId) {
        this.id = id;
        this.dataVencimento = Objects.requireNonNull(dataVencimento, "Data de vencimento é obrigatória");
        this.valor = validarValor(valor);
        this.descricao = validarDescricao(descricao);
        this.situacao = Objects.requireNonNull(situacao, "Situação é obrigatória");
        this.fornecedorId = Objects.requireNonNull(fornecedorId, "Fornecedor é obrigatório");
        this.dataPagamento = validarDataPagamento(situacao, dataPagamento);
    }

    public static Conta criar(LocalDate dataVencimento, BigDecimal valor, String descricao, Long fornecedorId) {
        return new Conta(null, dataVencimento, null, valor, descricao, SituacaoConta.PENDENTE, fornecedorId);
    }

    public static Conta reconstituir(UUID id, LocalDate dataVencimento, LocalDate dataPagamento,
                                     BigDecimal valor, String descricao, SituacaoConta situacao, Long fornecedorId) {
        return new Conta(id, dataVencimento, dataPagamento, valor, descricao, situacao, fornecedorId);
    }

    public void atualizar(LocalDate dataVencimento, BigDecimal valor, String descricao) {
        if (situacao == SituacaoConta.PAGO || situacao == SituacaoConta.CANCELADO) {
            throw new DomainException("Conta " + situacao.name().toLowerCase() + " não pode ser alterada");
        }
        this.dataVencimento = Objects.requireNonNull(dataVencimento);
        this.valor = validarValor(valor);
        this.descricao = validarDescricao(descricao);
    }

    public void alterarSituacao(SituacaoConta novaSituacao, LocalDate dataPagamentoInformada) {
        Objects.requireNonNull(novaSituacao, "Nova situação é obrigatória");

        if (situacao == SituacaoConta.CANCELADO) {
            throw new DomainException("Conta cancelada não pode ter situação alterada");
        }
        if (situacao == SituacaoConta.PAGO && novaSituacao == SituacaoConta.PENDENTE) {
            throw new DomainException("Conta paga não pode voltar para pendente");
        }
        if (situacao == SituacaoConta.PAGO && novaSituacao == SituacaoConta.CANCELADO) {
            throw new DomainException("Conta paga não pode ser cancelada");
        }
        if (novaSituacao == SituacaoConta.PAGO && situacao != SituacaoConta.PENDENTE) {
            throw new DomainException("Somente contas pendentes podem ser pagas");
        }

        this.situacao = novaSituacao;
        this.dataPagamento = validarDataPagamento(novaSituacao, dataPagamentoInformada);
    }

    private static BigDecimal validarValor(BigDecimal valor) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("Valor deve ser maior que zero");
        }
        return valor;
    }

    private static String validarDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new DomainException("Descrição é obrigatória");
        }
        return descricao.trim();
    }

    private static LocalDate validarDataPagamento(SituacaoConta situacao, LocalDate dataPagamento) {
        if (situacao == SituacaoConta.PAGO) {
            if (dataPagamento == null) {
                throw new DomainException("Data de pagamento é obrigatória para contas pagas");
            }
            return dataPagamento;
        }
        if (situacao != SituacaoConta.PAGO && dataPagamento != null) {
            throw new DomainException("Data de pagamento só é permitida para contas pagas");
        }
        return null;
    }

    public UUID getId() {
        return id;
    }

    public LocalDate getDataVencimento() {
        return dataVencimento;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public String getDescricao() {
        return descricao;
    }

    public SituacaoConta getSituacao() {
        return situacao;
    }

    public Long getFornecedorId() {
        return fornecedorId;
    }

    void atribuirId(UUID id) {
        this.id = id;
    }
}
