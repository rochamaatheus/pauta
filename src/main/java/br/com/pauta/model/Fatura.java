package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// cobrança de um contrato num mês (competência)
// os itens fazem parte da fatura (composição)
public class Fatura extends Entidade {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy");
    private static final BigDecimal MULTA = new BigDecimal("0.02");
    private static final BigDecimal JUROS_AO_MES = new BigDecimal("0.01");
    private static final BigDecimal DIAS_DO_MES = BigDecimal.valueOf(30);

    private final Contrato contrato;
    private final YearMonth competencia;
    private final LocalDate vencimento;
    private final List<ItemFatura> itens = new ArrayList<>();
    private LocalDate pagamento;
    private BigDecimal valorPago;

    // esse construtor é pra remontar a fatura quando lê do arquivo
    // pra criar uma nova usa o gerar()
    public Fatura(Contrato contrato, YearMonth competencia, LocalDate vencimento, List<ItemFatura> itens,
                  LocalDate pagamento, BigDecimal valorPago) {
        if (itens == null || itens.isEmpty()) {
            throw new RegraDeNegocioException("A fatura precisa de ao menos um item.");
        }
        this.contrato = contrato;
        this.competencia = competencia;
        this.vencimento = vencimento;
        this.itens.addAll(itens);
        this.pagamento = pagamento;
        this.valorPago = valorPago;
    }

    // RN08 e RN09: só gera pra contrato vigente e com valor maior que zero
    // vence no dia do contrato, no mês seguinte à competência
    // cada serviço com valor vira um item
    // a regra de uma fatura por contrato por mês fica no service, porque depende dos dados
    public static Fatura gerar(Contrato contrato, YearMonth competencia) {
        if (!contrato.vigenteEm(competencia)) {
            throw new RegraDeNegocioException("O contrato não está vigente em " + competencia.format(MES) + ".");
        }
        List<ItemFatura> itens = new ArrayList<>();
        for (Servico servico : contrato.getServicos()) {
            BigDecimal valor = servico.calcularValor(competencia);
            if (valor.signum() > 0) {
                itens.add(new ItemFatura(servico.toString(), valor));
            }
        }
        if (itens.isEmpty()) {
            throw new RegraDeNegocioException("Não há valor a cobrar em " + competencia.format(MES) + ".");
        }
        LocalDate vencimento = competencia.plusMonths(1).atDay(contrato.getDiaVencimento());
        return new Fatura(contrato, competencia, vencimento, itens, null, null);
    }

    public BigDecimal getValor() {
        BigDecimal total = Dinheiro.ZERO;
        for (ItemFatura item : itens) {
            total = total.add(item.getValor());
        }
        return total;
    }

    // RN10: depois do vencimento cobra multa de 2%
    // mais 1% de juros ao mês, proporcional aos dias
    public BigDecimal valorAtualizado(LocalDate data) {
        if (pagamento != null) {
            return valorPago;
        }
        BigDecimal valor = getValor();
        if (!data.isAfter(vencimento)) {
            return valor;
        }
        long diasDeAtraso = ChronoUnit.DAYS.between(vencimento, data);
        BigDecimal multa = Dinheiro.arredondar(valor.multiply(MULTA));
        BigDecimal juros = Dinheiro.arredondar(
                valor.multiply(JUROS_AO_MES).multiply(BigDecimal.valueOf(diasDeAtraso)).divide(DIAS_DO_MES, 10, RoundingMode.HALF_UP));
        return valor.add(multa).add(juros);
    }

    public SituacaoFatura situacao(LocalDate hoje) {
        if (pagamento != null) {
            return SituacaoFatura.PAGA;
        }
        return hoje.isAfter(vencimento) ? SituacaoFatura.ATRASADA : SituacaoFatura.ABERTA;
    }

    // RN11: fatura paga não paga de novo
    // guarda o valor que foi cobrado, com multa e juros
    public void registrarPagamento(LocalDate data) {
        if (pagamento != null) {
            throw new RegraDeNegocioException("A fatura já foi paga em " + pagamento.format(DATA) + ".");
        }
        this.valorPago = valorAtualizado(data);
        this.pagamento = data;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public YearMonth getCompetencia() {
        return competencia;
    }

    public LocalDate getVencimento() {
        return vencimento;
    }

    public LocalDate getPagamento() {
        return pagamento;
    }

    public BigDecimal getValorPago() {
        return valorPago;
    }

    public List<ItemFatura> getItens() {
        return Collections.unmodifiableList(itens);
    }

    @Override
    public String toString() {
        return "Fatura " + getId() + " - " + contrato.getCliente().getNome() + " - " + competencia;
    }
}
