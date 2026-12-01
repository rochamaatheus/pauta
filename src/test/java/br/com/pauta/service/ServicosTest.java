package br.com.pauta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pauta.exception.RegraDeNegocioException;
import br.com.pauta.model.Cliente;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.Inadimplencia;
import br.com.pauta.model.SituacaoFatura;
import br.com.pauta.model.Site;
import br.com.pauta.model.SocialMedia;
import br.com.pauta.repository.ClienteRepositorio;
import br.com.pauta.repository.ContratoRepositorio;
import br.com.pauta.repository.FaturaRepositorio;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ServicosTest {

    private static final YearMonth JAN = YearMonth.of(2026, 1);
    private static final YearMonth FEV = YearMonth.of(2026, 2);

    @TempDir
    Path pasta;

    private FaturaRepositorio faturaRepositorio;
    private ClienteService clientes;
    private ContratoService contratos;
    private FaturamentoService faturamento;
    private RelatorioService relatorios;

    @BeforeEach
    void montar() {
        ClienteRepositorio clienteRepositorio = new ClienteRepositorio(pasta);
        ContratoRepositorio contratoRepositorio = new ContratoRepositorio(pasta, clienteRepositorio);
        faturaRepositorio = new FaturaRepositorio(pasta, contratoRepositorio);
        clientes = new ClienteService(clienteRepositorio, contratoRepositorio);
        contratos = new ContratoService(contratoRepositorio, clienteRepositorio);
        faturamento = new FaturamentoService(contratoRepositorio, faturaRepositorio);
        relatorios = new RelatorioService(faturaRepositorio);
    }

    // 1000,00 por mês, vence dia 10
    private Contrato contratoDe(Cliente cliente) {
        return contratos.criar(cliente.getId(), LocalDate.of(2026, 1, 5), 10,
                new SocialMedia("Instagram", JAN, 10, new BigDecimal("100")));
    }

    @Test
    void documentoRepetidoNaoPassaMesmoComPontuacao() {
        clientes.cadastrar("Padaria", "123.456.789-09", "", "");
        assertThrows(RegraDeNegocioException.class, () -> clientes.cadastrar("Outra", "12345678909", "", ""));
    }

    @Test
    void clienteComContratoNaoPodeSerRemovido() {
        Cliente cliente = clientes.cadastrar("Padaria", "12345678909", "", "");
        contratoDe(cliente);
        assertThrows(RegraDeNegocioException.class, () -> clientes.remover(cliente.getId()));
        Cliente semContrato = clientes.cadastrar("Livre", "98765432100", "", "");
        clientes.remover(semContrato.getId());
        assertEquals(1, clientes.listar().size());
    }

    @Test
    void gerarDuasVezesNoMesmoMesNaoDuplica() {
        contratoDe(clientes.cadastrar("Padaria", "12345678909", "", ""));
        assertEquals(1, faturamento.gerarFaturas(JAN).size());
        assertEquals(0, faturamento.gerarFaturas(JAN).size());
        assertEquals(1, faturamento.listar(0, null, null, LocalDate.of(2026, 1, 20)).size());
    }

    @Test
    void naoGeraParaEncerradoNemSemValor() {
        Cliente cliente = clientes.cadastrar("Padaria", "12345678909", "", "");
        Contrato encerrado = contratoDe(cliente);
        contratos.encerrar(encerrado.getId(), LocalDate.of(2026, 1, 31));
        // site em 1 parcela: cobra em jan e depois não tem mais valor
        contratos.criar(cliente.getId(), LocalDate.of(2026, 1, 1), 5, new Site("Site", JAN, new BigDecimal("900"), 1));
        assertEquals(2, faturamento.gerarFaturas(JAN).size());
        assertTrue(faturamento.gerarFaturas(FEV).isEmpty());
    }

    @Test
    void alteracaoDoContratoVaiParaOArquivo() {
        Contrato contrato = contratoDe(clientes.cadastrar("Padaria", "12345678909", "", ""));
        contratos.adicionarServico(contrato.getId(), new SocialMedia("TikTok", JAN, 4, new BigDecimal("50")));
        ClienteRepositorio clientes2 = new ClienteRepositorio(pasta);
        ContratoRepositorio contratos2 = new ContratoRepositorio(pasta, clientes2);
        assertEquals(2, contratos2.buscarPorId(contrato.getId()).getServicos().size());
    }

    @Test
    void pagamentoFiltrosEReceita() {
        Cliente a = clientes.cadastrar("Padaria", "12345678909", "", "");
        Cliente b = clientes.cadastrar("Mercado", "98765432100", "", "");
        contratoDe(a);
        contratoDe(b);
        List<Fatura> geradas = faturamento.gerarFaturas(JAN); // vencem 10/02
        // a paga em dia, b fica devendo
        faturamento.registrarPagamento(geradas.get(0).getId(), LocalDate.of(2026, 2, 10));
        LocalDate hoje = LocalDate.of(2026, 3, 12); // 30 dias depois do vencimento

        assertEquals(1, faturamento.listar(b.getId(), null, null, hoje).size());
        assertEquals(1, faturamento.listar(0, JAN, SituacaoFatura.ATRASADA, hoje).size());
        assertEquals(new BigDecimal("2000.00"), relatorios.faturado(JAN));
        assertEquals(new BigDecimal("1000.00"), relatorios.recebido(JAN));

        List<Inadimplencia> atrasados = relatorios.inadimplencia(hoje);
        assertEquals(1, atrasados.size());
        assertEquals(b.getId(), atrasados.get(0).getCliente().getId());
        // 1000 + multa 20 + juros 1% de 30 dias = 10
        assertEquals(new BigDecimal("1030.00"), atrasados.get(0).getTotal(hoje));
    }

    @Test
    void pagamentoAntesDoMesDaFaturaNaoPassa() {
        contratoDe(clientes.cadastrar("Padaria", "12345678909", "", ""));
        Fatura fatura = faturamento.gerarFaturas(FEV).get(0);
        assertThrows(RegraDeNegocioException.class,
                () -> faturamento.registrarPagamento(fatura.getId(), LocalDate.of(2026, 1, 15)));
    }

    @Test
    void buscarInexistenteAvisaEmVezDeNull() {
        assertThrows(RegraDeNegocioException.class, () -> clientes.buscar(99));
        assertThrows(RegraDeNegocioException.class, () -> contratos.buscar(99));
        assertThrows(RegraDeNegocioException.class, () -> faturamento.buscar(99));
    }
}
