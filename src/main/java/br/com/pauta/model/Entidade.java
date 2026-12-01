package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;

// base de tudo que vai pra arquivo
// o id começa em 0 (ainda não salvo) e quem define é o repositório, uma vez só
public abstract class Entidade {

    private int id;

    public int getId() {
        return id;
    }

    public void definirId(int id) {
        if (this.id != 0) {
            throw new IllegalStateException("O identificador já foi definido: " + this.id);
        }
        if (id <= 0) {
            throw new IllegalArgumentException("O identificador deve ser positivo.");
        }
        this.id = id;
    }

    // valida texto obrigatório e já tira os espaços das pontas
    protected static String exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new RegraDeNegocioException(campo + " é obrigatório.");
        }
        return valor.trim();
    }
}
