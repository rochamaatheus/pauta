package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

// RN06: valor total dividido em parcelas por mês
// a última parcela fica com os centavos que sobram
// depois dela não cobra mais nada
public class Site extends Servico {

    private final BigDecimal valorTotal;
    private final int parcelas;

    public Site(String descricao, YearMonth inicioCobranca, BigDecimal valorTotal, int parcelas) {
        super(descricao, inicioCobranca);
        if (parcelas <= 0) {
            throw new RegraDeNegocioException("O número de parcelas deve ser maior que zero.");
        }
        this.valorTotal = Dinheiro.arredondar(exigirNaoNegativo(valorTotal, "O valor total"));
        this.parcelas = parcelas;
    }

    @Override
    protected BigDecimal calcular(YearMonth competencia) {
        int numeroDaParcela = (int) ChronoUnit.MONTHS.between(getInicioCobranca(), competencia) + 1;
        if (numeroDaParcela > parcelas) {
            return Dinheiro.ZERO;
        }
        BigDecimal parcela = valorTotal.divide(BigDecimal.valueOf(parcelas), 2, RoundingMode.HALF_UP);
        if (numeroDaParcela == parcelas) {
            BigDecimal jaCobrado = parcela.multiply(BigDecimal.valueOf(parcelas - 1L));
            return valorTotal.subtract(jaCobrado);
        }
        return parcela;
    }

    @Override
    public TipoServico getTipo() {
        return TipoServico.SITE;
    }

    public BigDecimal getValorTotal() {
        return valorTotal;
    }

    public int getParcelas() {
        return parcelas;
    }
}
