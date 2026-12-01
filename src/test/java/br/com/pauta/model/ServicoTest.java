package br.com.pauta.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.YearMonth;
import org.junit.jupiter.api.Test;

class ServicoTest {

    private static final YearMonth JAN = YearMonth.of(2026, 1);

    private static BigDecimal v(String valor) {
        return new BigDecimal(valor);
    }

    @Test
    void trafegoPagoCobraPorcentagemQuandoMaiorQueATaxa() {
        // 15% de 10000 = 1500, maior que a taxa de 800
        Servico s = new TrafegoPago("Google Ads", JAN, v("10000"), v("15"), v("800"));
        assertEquals(v("1500.00"), s.calcularValor(JAN));
    }

    @Test
    void trafegoPagoCobraTaxaMinimaQuandoPorcentagemEMenor() {
        // 15% de 2000 = 300, então vale a taxa de 800
        Servico s = new TrafegoPago("Meta Ads", JAN, v("2000"), v("15"), v("800"));
        assertEquals(v("800.00"), s.calcularValor(JAN));
    }

    @Test
    void socialMediaMultiplicaPostsPeloValor() {
        Servico s = new SocialMedia("Instagram", JAN, 12, v("45.50"));
        assertEquals(v("546.00"), s.calcularValor(JAN));
    }

    @Test
    void siteUltimaParcelaAbsorveCentavosEDepoisZera() {
        // 100 em 3 parcelas: 33,33 + 33,33 + 33,34
        Servico s = new Site("Institucional", JAN, v("100"), 3);
        assertEquals(v("33.33"), s.calcularValor(JAN));
        assertEquals(v("33.33"), s.calcularValor(JAN.plusMonths(1)));
        assertEquals(v("33.34"), s.calcularValor(JAN.plusMonths(2)));
        assertEquals(v("0.00"), s.calcularValor(JAN.plusMonths(3)));
    }

    @Test
    void naoCobraAntesDoMesDeInicio() {
        Servico s = new SocialMedia("Instagram", JAN, 10, v("10"));
        assertEquals(v("0.00"), s.calcularValor(JAN.minusMonths(1)));
    }

    @Test
    void polimorfismoCadaSubclasseCalculaSeuJeito() {
        // a lista é de Servico, ninguém precisa saber o tipo
        Servico[] todos = {
            new TrafegoPago("a", JAN, v("1000"), v("10"), v("50")),
            new SocialMedia("b", JAN, 2, v("10")),
            new Site("c", JAN, v("90"), 3)
        };
        BigDecimal total = Dinheiro.ZERO;
        for (Servico s : todos) {
            total = total.add(s.calcularValor(JAN));
        }
        assertEquals(v("150.00"), total); // 100 + 20 + 30
    }
}
