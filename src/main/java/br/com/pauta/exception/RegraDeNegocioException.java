package br.com.pauta.exception;

// quando alguma regra de negócio é violada (ex: pagar fatura já paga)
// a mensagem já é pro usuário, pode mostrar direto no menu
public class RegraDeNegocioException extends RuntimeException {

    public RegraDeNegocioException(String mensagem) {
        super(mensagem);
    }
}
