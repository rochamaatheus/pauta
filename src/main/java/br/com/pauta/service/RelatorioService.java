package br.com.pauta.service;

import br.com.pauta.model.Cliente;
import br.com.pauta.model.Dinheiro;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.Inadimplencia;
import br.com.pauta.model.SituacaoFatura;
import br.com.pauta.repository.FaturaRepositorio;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// RF08: relatórios montados a partir das faturas
public class RelatorioService {

    private final FaturaRepositorio faturas;

    public RelatorioService(FaturaRepositorio faturas) {
        this.faturas = faturas;
    }

    // junta as faturas atrasadas de cada cliente
    // a ordem é a do primeiro atraso encontrado
    public List<Inadimplencia> inadimplencia(LocalDate data) {
        Map<Integer, List<Fatura>> atrasadasPorCliente = new LinkedHashMap<>();
        Map<Integer, Cliente> clientes = new LinkedHashMap<>();
        for (Fatura fatura : faturas.listar()) {
            if (fatura.situacao(data) == SituacaoFatura.ATRASADA) {
                Cliente cliente = fatura.getContrato().getCliente();
                clientes.put(cliente.getId(), cliente);
                List<Fatura> doCliente = atrasadasPorCliente.get(cliente.getId());
                if (doCliente == null) {
                    doCliente = new ArrayList<>();
                    atrasadasPorCliente.put(cliente.getId(), doCliente);
                }
                doCliente.add(fatura);
            }
        }
        List<Inadimplencia> resultado = new ArrayList<>();
        for (Map.Entry<Integer, List<Fatura>> entrada : atrasadasPorCliente.entrySet()) {
            resultado.add(new Inadimplencia(clientes.get(entrada.getKey()), entrada.getValue()));
        }
        return resultado;
    }

    // soma o valor das faturas do mês, pagas ou não
    public BigDecimal faturado(YearMonth competencia) {
        BigDecimal total = Dinheiro.ZERO;
        for (Fatura fatura : faturas.listar()) {
            if (fatura.getCompetencia().equals(competencia)) {
                total = total.add(fatura.getValor());
            }
        }
        return total;
    }

    // soma o que entrou de verdade nas faturas do mês, já com multa e juros
    public BigDecimal recebido(YearMonth competencia) {
        BigDecimal total = Dinheiro.ZERO;
        for (Fatura fatura : faturas.listar()) {
            if (fatura.getCompetencia().equals(competencia) && fatura.getValorPago() != null) {
                total = total.add(fatura.getValorPago());
            }
        }
        return total;
    }
}
