package br.com.pauta.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContratoFaturaTest {

    private static final YearMonth JAN = YearMonth.of(2026, 1);

    private Cliente cliente;
    private Contrato contrato;

    @BeforeEach
    void montar() {
        cliente = new Cliente("Padaria Exemplo", "123.456.789-09", "", "");
        // 1000,00 por mês, vence dia 10
        contrato = new Contrato(cliente, LocalDate.of(2026, 1, 5), 10,
                new SocialMedia("Instagram", JAN, 10, new BigDecimal("100")));
    }

    @Test
    void documentoInvalidoNaoPassa() {
        assertThrows(RegraDeNegocioException.class, () -> new Cliente("X", "123", "", ""));
    }

    @Test
    void documentoFicaSoComDigitos() {
        assertEquals("12345678909", cliente.getDocumento());
    }

    @Test
    void naoRemoveOUltimoServico() {
        assertThrows(RegraDeNegocioException.class, () -> contrato.removerServico(0));
        contrato.adicionarServico(new Site("Site", JAN, new BigDecimal("300"), 3));
        contrato.removerServico(0);
        assertEquals(1, contrato.getServicos().size());
    }

    @Test
    void vigenciaTerminaNoMesDoEncerramento() {
        contrato.encerrar(LocalDate.of(2026, 3, 15));
        assertTrue(contrato.vigenteEm(YearMonth.of(2026, 3)));
        assertFalse(contrato.vigenteEm(YearMonth.of(2026, 4)));
        assertFalse(contrato.vigenteEm(YearMonth.of(2025, 12)));
    }

    @Test
    void foraDaVigenciaOValorEZero() {
        contrato.encerrar(LocalDate.of(2026, 3, 15));
        assertEquals(new BigDecimal("1000.00"), contrato.calcularValor(YearMonth.of(2026, 3)));
        assertEquals(new BigDecimal("0.00"), contrato.calcularValor(YearMonth.of(2026, 4)));
        assertEquals(new BigDecimal("0.00"), contrato.calcularValor(YearMonth.of(2025, 12)));
    }

    @Test
    void faturaVenceNoMesSeguinte() {
        Fatura fatura = Fatura.gerar(contrato, JAN);
        assertEquals(LocalDate.of(2026, 2, 10), fatura.getVencimento());
        assertEquals(new BigDecimal("1000.00"), fatura.getValor());
    }

    @Test
    void naoGeraFaturaForaDaVigencia() {
        assertThrows(RegraDeNegocioException.class, () -> Fatura.gerar(contrato, YearMonth.of(2025, 12)));
    }

    @Test
    void multaEJurosProporcionaisAosDias() {
        Fatura fatura = Fatura.gerar(contrato, JAN);
        // no vencimento ainda não tem encargo
        assertEquals(new BigDecimal("1000.00"), fatura.valorAtualizado(LocalDate.of(2026, 2, 10)));
        // 15 dias: multa 20,00 + juros 1% * 15/30 = 5,00
        assertEquals(new BigDecimal("1025.00"), fatura.valorAtualizado(LocalDate.of(2026, 2, 25)));
        assertEquals(SituacaoFatura.ATRASADA, fatura.situacao(LocalDate.of(2026, 2, 11)));
        assertEquals(SituacaoFatura.ABERTA, fatura.situacao(LocalDate.of(2026, 2, 10)));
    }

    @Test
    void pagamentoGuardaValorComEncargosENaoPagaDuasVezes() {
        Fatura fatura = Fatura.gerar(contrato, JAN);
        fatura.registrarPagamento(LocalDate.of(2026, 2, 25));
        assertEquals(new BigDecimal("1025.00"), fatura.getValorPago());
        assertEquals(SituacaoFatura.PAGA, fatura.situacao(LocalDate.of(2026, 6, 1)));
        assertThrows(RegraDeNegocioException.class, () -> fatura.registrarPagamento(LocalDate.of(2026, 3, 1)));
    }

    @Test
    void itensNaoMudamQuandoOContratoMuda() {
        Fatura fatura = Fatura.gerar(contrato, JAN);
        contrato.adicionarServico(new Site("Site", JAN, new BigDecimal("300"), 3));
        assertEquals(new BigDecimal("1000.00"), fatura.getValor());
    }
}
