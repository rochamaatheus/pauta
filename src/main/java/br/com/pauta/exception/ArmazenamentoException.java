package br.com.pauta.exception;

// erro ao ler ou gravar os arquivos
// guarda o erro original de E/S como causa
public class ArmazenamentoException extends RuntimeException {

    public ArmazenamentoException(String mensagem) {
        super(mensagem);
    }

    public ArmazenamentoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
