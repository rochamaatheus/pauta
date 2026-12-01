package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;

// serviço contratado
// cada tipo cobra de um jeito, por isso é abstrata
// as filhas definem o calcular() e quem usa nem precisa saber qual é
public abstract class Servico {

    private final String descricao;
    private final YearMonth inicioCobranca;

    protected Servico(String descricao, YearMonth inicioCobranca) {
        if (descricao == null || descricao.isBlank()) {
            throw new RegraDeNegocioException("A descrição do serviço é obrigatória.");
        }
        if (inicioCobranca == null) {
            throw new RegraDeNegocioException("O mês de início da cobrança é obrigatório.");
        }
        this.descricao = descricao.trim();
        this.inicioCobranca = inicioCobranca;
    }

    // RN07: antes do mês de início não cobra nada
    // depois disso quem calcula é a subclasse
    public final BigDecimal calcularValor(YearMonth competencia) {
        if (competencia.isBefore(inicioCobranca)) {
            return Dinheiro.ZERO;
        }
        return Dinheiro.arredondar(calcular(competencia));
    }

    // cada tipo de serviço implementa a sua regra aqui
    protected abstract BigDecimal calcular(YearMonth competencia);

    public abstract TipoServico getTipo();

    public String getDescricao() {
        return descricao;
    }

    public YearMonth getInicioCobranca() {
        return inicioCobranca;
    }

    protected static BigDecimal exigirNaoNegativo(BigDecimal valor, String campo) {
        if (valor == null || valor.signum() < 0) {
            throw new RegraDeNegocioException(campo + " não pode ser negativo.");
        }
        return valor;
    }

    @Override
    public String toString() {
        return getTipo().getNome() + " - " + descricao;
    }
}
