package br.com.pauta.repository;

import br.com.pauta.model.Entidade;
import java.util.List;

// o que todo repositório precisa ter
// quem usa não precisa saber onde nem como os dados ficam guardados
public interface Repositorio<T extends Entidade> {

    // se o id ainda é 0 cria um novo, senão atualiza
    // grava no arquivo e devolve o próprio item
    T salvar(T item);

    // devolve null se não achar
    T buscarPorId(int id);

    // copia da lista, na ordem de criação
    List<T> listar();

    // remove e grava no arquivo
    // se o id não existe não faz nada
    void remover(int id);
}
