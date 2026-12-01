package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// acordo entre a agência e um cliente
// tem um Cliente (associação) e é composto pelos Servicos
// os serviços só existem dentro do contrato
public class Contrato extends Entidade {

    private final Cliente cliente;
    private final LocalDate inicio;
    private final int diaVencimento;
    private final List<Servico> servicos = new ArrayList<>();
    private LocalDate fim;
    private StatusContrato status;

    // contrato novo, já nasce ativo e com o primeiro serviço (RN03)
    public Contrato(Cliente cliente, LocalDate inicio, int diaVencimento, Servico primeiroServico) {
        this(cliente, inicio, diaVencimento, null, StatusContrato.ATIVO, List.of(exigirServico(primeiroServico)));
    }

    // remonta um contrato que já existe (leitura do arquivo)
    public Contrato(Cliente cliente, LocalDate inicio, int diaVencimento, LocalDate fim,
                    StatusContrato status, List<Servico> servicos) {
        if (cliente == null) {
            throw new RegraDeNegocioException("O contrato precisa de um cliente.");
        }
        if (inicio == null) {
            throw new RegraDeNegocioException("A data de início é obrigatória.");
        }
        if (diaVencimento < 1 || diaVencimento > 28) {
            throw new RegraDeNegocioException("O dia de vencimento deve ficar entre 1 e 28.");
        }
        if (servicos == null || servicos.isEmpty()) {
            throw new RegraDeNegocioException("O contrato precisa de ao menos um serviço.");
        }
        if ((status == StatusContrato.ENCERRADO) != (fim != null)) {
            throw new RegraDeNegocioException("Contrato encerrado precisa ter data de encerramento.");
        }
        this.cliente = cliente;
        this.inicio = inicio;
        this.diaVencimento = diaVencimento;
        this.fim = fim;
        this.status = status;
        this.servicos.addAll(servicos);
    }

    private static Servico exigirServico(Servico servico) {
        if (servico == null) {
            throw new RegraDeNegocioException("O contrato precisa de ao menos um serviço.");
        }
        return servico;
    }

    public void adicionarServico(Servico servico) {
        exigirAtivo();
        servicos.add(exigirServico(servico));
    }

    // RN03: não deixa remover o último serviço
    // o índice começa em 0
    public void removerServico(int indice) {
        exigirAtivo();
        if (indice < 0 || indice >= servicos.size()) {
            throw new RegraDeNegocioException("Serviço inexistente.");
        }
        if (servicos.size() == 1) {
            throw new RegraDeNegocioException("O contrato precisa manter ao menos um serviço.");
        }
        servicos.remove(indice);
    }

    // soma o que cada serviço cobra no mês
    public BigDecimal calcularValor(YearMonth competencia) {
        BigDecimal total = Dinheiro.ZERO;
        // fora da vigência (antes do início ou depois do encerramento) não cobra nada
        if (!vigenteEm(competencia)) {
            return total;
        }
        for (Servico servico : servicos) {
            total = total.add(servico.calcularValor(competencia));
        }
        return total;
    }

    // RN12: vale do mês de início até o mês do encerramento, incluindo ele
    public boolean vigenteEm(YearMonth competencia) {
        if (competencia.isBefore(YearMonth.from(inicio))) {
            return false;
        }
        return fim == null || !competencia.isAfter(YearMonth.from(fim));
    }

    public void encerrar(LocalDate data) {
        exigirAtivo();
        if (data == null || data.isBefore(inicio)) {
            throw new RegraDeNegocioException("A data de encerramento não pode ser anterior ao início.");
        }
        this.fim = data;
        this.status = StatusContrato.ENCERRADO;
    }

    private void exigirAtivo() {
        if (status == StatusContrato.ENCERRADO) {
            throw new RegraDeNegocioException("O contrato está encerrado.");
        }
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getInicio() {
        return inicio;
    }

    public LocalDate getFim() {
        return fim;
    }

    public int getDiaVencimento() {
        return diaVencimento;
    }

    public StatusContrato getStatus() {
        return status;
    }

    // lista só pra leitura, pra mudar tem que usar adicionar/remover
    public List<Servico> getServicos() {
        return Collections.unmodifiableList(servicos);
    }

    @Override
    public String toString() {
        return "Contrato " + getId() + " - " + cliente.getNome() + " (" + status + ")";
    }
}
