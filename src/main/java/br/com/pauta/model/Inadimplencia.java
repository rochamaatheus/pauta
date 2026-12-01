package br.com.pauta.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// resumo de um cliente em atraso, junta as faturas atrasadas dele
// não vai pra arquivo, é só pro relatório
public class Inadimplencia {

    private final Cliente cliente;
    private final List<Fatura> faturas = new ArrayList<>();

    public Inadimplencia(Cliente cliente, List<Fatura> faturas) {
        this.cliente = cliente;
        this.faturas.addAll(faturas);
    }

    // total que o cliente deve na data, já com multa e juros
    public BigDecimal getTotal(LocalDate data) {
        BigDecimal total = Dinheiro.ZERO;
        for (Fatura fatura : faturas) {
            total = total.add(fatura.valorAtualizado(data));
        }
        return total;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public List<Fatura> getFaturas() {
        return Collections.unmodifiableList(faturas);
    }
}
