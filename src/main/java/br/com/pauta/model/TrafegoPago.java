package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;

// RN04: cobra o maior entre a porcentagem da verba e a taxa mínima
public class TrafegoPago extends Servico {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    private final BigDecimal verbaMensal;
    private final BigDecimal percentual;
    private final BigDecimal taxaMinima;

    // percentual em pontos, 15 = 15% da verba
    public TrafegoPago(String descricao, YearMonth inicioCobranca, BigDecimal verbaMensal,
                       BigDecimal percentual, BigDecimal taxaMinima) {
        super(descricao, inicioCobranca);
        this.verbaMensal = exigirNaoNegativo(verbaMensal, "A verba");
        this.percentual = exigirNaoNegativo(percentual, "O percentual");
        this.taxaMinima = exigirNaoNegativo(taxaMinima, "A taxa mínima");
        if (percentual.compareTo(CEM) > 0) {
            throw new RegraDeNegocioException("O percentual não pode passar de 100.");
        }
    }

    @Override
    protected BigDecimal calcular(YearMonth competencia) {
        BigDecimal porcentagem = verbaMensal.multiply(percentual).divide(CEM);
        return porcentagem.max(taxaMinima);
    }

    @Override
    public TipoServico getTipo() {
        return TipoServico.TRAFEGO_PAGO;
    }

    public BigDecimal getVerbaMensal() {
        return verbaMensal;
    }

    public BigDecimal getPercentual() {
        return percentual;
    }

    public BigDecimal getTaxaMinima() {
        return taxaMinima;
    }
}
