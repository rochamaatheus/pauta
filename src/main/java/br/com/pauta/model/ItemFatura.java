package br.com.pauta.model;

import java.math.BigDecimal;

// linha da fatura, guarda descrição e valor da época
// se o contrato mudar depois ela continua igual (RN11)
public class ItemFatura {

    private final String descricao;
    private final BigDecimal valor;

    public ItemFatura(String descricao, BigDecimal valor) {
        this.descricao = descricao;
        this.valor = Dinheiro.arredondar(valor);
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getValor() {
        return valor;
    }
}
