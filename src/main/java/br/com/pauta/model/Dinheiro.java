package br.com.pauta.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

// deixa todo valor em reais com 2 casas
// arredonda pra cima a partir do 5
public final class Dinheiro {

    public static final BigDecimal ZERO = arredondar(BigDecimal.ZERO);

    private Dinheiro() {
    }

    public static BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
