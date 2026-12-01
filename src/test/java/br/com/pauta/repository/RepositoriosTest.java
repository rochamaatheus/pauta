package br.com.pauta.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pauta.model.Cliente;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.Site;
import br.com.pauta.model.SocialMedia;
import br.com.pauta.model.TrafegoPago;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class RepositoriosTest {

    private static final YearMonth JAN = YearMonth.of(2026, 1);

    @TempDir
    Path pasta;

    @Test
    void salvarFecharECarregarMantemTudo() {
        // primeira "execução do programa"
        ClienteRepositorio clientes = new ClienteRepositorio(pasta);
        ContratoRepositorio contratos = new ContratoRepositorio(pasta, clientes);
        FaturaRepositorio faturas = new FaturaRepositorio(pasta, contratos);

        Cliente cliente = clientes.salvar(new Cliente("Loja; \"Exemplo\"", "12345678000199", "a@b.com", "4799999"));
        Contrato contrato = new Contrato(cliente, LocalDate.of(2026, 1, 5), 10,
                new TrafegoPago("Ads", JAN, new BigDecimal("5000"), new BigDecimal("12.5"), new BigDecimal("400")));
        contrato.adicionarServico(new SocialMedia("Insta", JAN, 8, new BigDecimal("50")));
        contrato.adicionarServico(new Site("Site", JAN, new BigDecimal("100"), 3));
        contratos.salvar(contrato);
        Fatura fatura = faturas.salvar(Fatura.gerar(contrato, JAN));
        fatura.registrarPagamento(LocalDate.of(2026, 2, 12));
        faturas.salvar(fatura);

        // segunda execução: tudo novo, só o que está nos arquivos
        ClienteRepositorio clientes2 = new ClienteRepositorio(pasta);
        ContratoRepositorio contratos2 = new ContratoRepositorio(pasta, clientes2);
        FaturaRepositorio faturas2 = new FaturaRepositorio(pasta, contratos2);

        Cliente c = clientes2.buscarPorId(cliente.getId());
        assertEquals("Loja; \"Exemplo\"", c.getNome());
        Contrato k = contratos2.buscarPorId(contrato.getId());
        assertEquals(3, k.getServicos().size());
        assertEquals(TrafegoPago.class, k.getServicos().get(0).getClass());
        assertEquals(contrato.calcularValor(JAN), k.calcularValor(JAN));
        Fatura f = faturas2.buscarPorId(fatura.getId());
        assertEquals(fatura.getValor(), f.getValor());
        assertEquals(fatura.getValorPago(), f.getValorPago());
        assertEquals(LocalDate.of(2026, 2, 12), f.getPagamento());
        assertNotNull(faturas2.buscarPorContratoECompetencia(k, JAN));
        assertTrue(clientes2.getAvisos().isEmpty());
    }

    @Test
    void idsNaoSeRepetemDepoisDeRemover() {
        ClienteRepositorio clientes = new ClienteRepositorio(pasta);
        Cliente a = clientes.salvar(new Cliente("A", "12345678909", "", ""));
        Cliente b = clientes.salvar(new Cliente("B", "98765432100", "", ""));
        clientes.remover(b.getId());
        ClienteRepositorio recarregado = new ClienteRepositorio(pasta);
        Cliente c = recarregado.salvar(new Cliente("C", "11122233344", "", ""));
        assertEquals(a.getId() + 1, c.getId()); // o 2 foi removido, o próximo reaproveita porque é o maior + 1
        assertNull(recarregado.buscarPorId(b.getId() + 5));
    }

    @Test
    void buscasPorDocumentoENome() {
        ClienteRepositorio clientes = new ClienteRepositorio(pasta);
        clientes.salvar(new Cliente("Padaria Sol", "12345678909", "", ""));
        assertNotNull(clientes.buscarPorDocumento("123.456.789-09"));
        assertNull(clientes.buscarPorDocumento("00000000000"));
        assertEquals(1, clientes.buscarPorNome("sol").size());
    }

    @Test
    void linhaCorrompidaViraAvisoESistemaContinua() throws IOException {
        Files.writeString(pasta.resolve("clientes.csv"),
                "id;nome;documento;email;telefone\n"
                + "1;Bom;12345678909;;\n"
                + "2;Ruim;123;;\n"
                + "x;Pior;12345678909;;\n", StandardCharsets.UTF_8);
        ClienteRepositorio clientes = new ClienteRepositorio(pasta);
        assertEquals(1, clientes.listar().size());
        assertEquals(2, clientes.getAvisos().size());
        assertTrue(Files.exists(pasta.resolve("clientes.csv.corrompido")));
    }
}
