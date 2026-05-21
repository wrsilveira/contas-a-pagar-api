package br.com.desafio.contaspagar.domain.model;

import br.com.desafio.contaspagar.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ContaTest {

    @Test
    void deveCriarContaPendenteComValorPositivo() {
        Conta conta = Conta.criar(LocalDate.of(2026, 6, 1), new BigDecimal("150.00"), "Energia", 1L);

        assertEquals(SituacaoConta.PENDENTE, conta.getSituacao());
        assertNull(conta.getDataPagamento());
        assertEquals(new BigDecimal("150.00"), conta.getValor());
    }

    @Test
    void naoDeveAceitarValorZeroOuNegativo() {
        assertThrows(DomainException.class, () ->
                Conta.criar(LocalDate.now(), BigDecimal.ZERO, "Teste", 1L));
        assertThrows(DomainException.class, () ->
                Conta.criar(LocalDate.now(), new BigDecimal("-10"), "Teste", 1L));
    }

    @Test
    void naoDevePermitirContaPagaVoltarParaPendente() {
        Conta conta = Conta.reconstituir(
                null,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 10),
                new BigDecimal("100.00"),
                "Aluguel",
                SituacaoConta.PAGO,
                1L
        );

        DomainException ex = assertThrows(DomainException.class, () ->
                conta.alterarSituacao(SituacaoConta.PENDENTE, null));

        assertTrue(ex.getMessage().contains("pendente"));
    }

    @Test
    void deveExigirDataPagamentoAoMarcarComoPago() {
        Conta conta = Conta.criar(LocalDate.of(2026, 6, 1), new BigDecimal("80.00"), "Internet", 1L);

        assertThrows(DomainException.class, () ->
                conta.alterarSituacao(SituacaoConta.PAGO, null));
    }

    @Test
    void devePagarContaPendenteComDataPagamento() {
        Conta conta = Conta.criar(LocalDate.of(2026, 6, 1), new BigDecimal("80.00"), "Internet", 1L);
        LocalDate pagamento = LocalDate.of(2026, 6, 5);

        conta.alterarSituacao(SituacaoConta.PAGO, pagamento);

        assertEquals(SituacaoConta.PAGO, conta.getSituacao());
        assertEquals(pagamento, conta.getDataPagamento());
    }

    @Test
    void naoDeveAlterarContaCancelada() {
        Conta conta = Conta.reconstituir(
                null,
                LocalDate.of(2026, 5, 1),
                null,
                new BigDecimal("50.00"),
                "Serviço",
                SituacaoConta.CANCELADO,
                1L
        );

        assertThrows(DomainException.class, () ->
                conta.alterarSituacao(SituacaoConta.PENDENTE, null));
    }

    @Test
    void naoDeveAtualizarContaPaga() {
        Conta conta = Conta.reconstituir(
                null,
                LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 2),
                new BigDecimal("200.00"),
                "Fornecedor X",
                SituacaoConta.PAGO,
                1L
        );

        assertThrows(DomainException.class, () ->
                conta.atualizar(LocalDate.of(2026, 6, 1), new BigDecimal("300.00"), "Novo"));
    }
}
