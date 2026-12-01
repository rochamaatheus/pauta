package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;
import java.math.BigDecimal;
import java.time.YearMonth;

// RN05: posts do mês vezes o valor de cada post
public class SocialMedia extends Servico {

    private final int postsPorMes;
    private final BigDecimal valorPorPost;

    public SocialMedia(String descricao, YearMonth inicioCobranca, int postsPorMes, BigDecimal valorPorPost) {
        super(descricao, inicioCobranca);
        if (postsPorMes <= 0) {
            throw new RegraDeNegocioException("A quantidade de posts deve ser maior que zero.");
        }
        this.postsPorMes = postsPorMes;
        this.valorPorPost = exigirNaoNegativo(valorPorPost, "O valor por post");
    }

    @Override
    protected BigDecimal calcular(YearMonth competencia) {
        return valorPorPost.multiply(BigDecimal.valueOf(postsPorMes));
    }

    @Override
    public TipoServico getTipo() {
        return TipoServico.SOCIAL_MEDIA;
    }

    public int getPostsPorMes() {
        return postsPorMes;
    }

    public BigDecimal getValorPorPost() {
        return valorPorPost;
    }
}
