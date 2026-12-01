package br.com.pauta.repository;

import br.com.pauta.model.Entidade;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// mantém tudo na memória e regrava o CSV a cada alteração
// cada filha só diz como virar texto e voltar
// a primeira coluna do arquivo é sempre o id
public abstract class RepositorioCsv<T extends Entidade> implements Repositorio<T> {

    private final ArquivoCsv arquivo;
    private final Map<Integer, T> itens = new LinkedHashMap<>();
    private final List<String> avisos = new ArrayList<>();
    private int proximoId = 1;

    protected RepositorioCsv(ArquivoCsv arquivo) {
        this.arquivo = arquivo;
    }

    // campos da entidade em texto, começando pelo id
    protected abstract List<String> paraCampos(T item);

    // monta a entidade a partir dos campos (já com o id)
    // se tiver algo inválido pode lançar exceção
    protected abstract T deCampos(List<String> campos);

    // gancho pra gravar o que fica em outro arquivo
    // por padrão não faz nada
    protected void salvarComplementos(Collection<T> todos) {
    }

    // lê o arquivo
    // linha inválida não derruba o sistema, vira aviso e é ignorada
    // antes disso o arquivo original é copiado pra .corrompido
    // a subclasse chama no construtor, depois de preparar o que precisa
    protected final void carregar() {
        int numeroDaLinha = 1; // a 1 é o cabeçalho
        for (List<String> campos : arquivo.ler()) {
            numeroDaLinha++;
            try {
                T item = deCampos(campos);
                if (itens.containsKey(item.getId())) {
                    throw new IllegalArgumentException("id repetido " + item.getId());
                }
                itens.put(item.getId(), item);
                proximoId = Math.max(proximoId, item.getId() + 1);
            } catch (RuntimeException e) {
                avisos.add(arquivo.getCaminho().getFileName() + ", linha " + numeroDaLinha
                        + ": ignorada (" + e.getMessage() + ")");
            }
        }
        if (!avisos.isEmpty()) {
            arquivo.guardarCopiaDeSeguranca();
        }
    }

    @Override
    public T salvar(T item) {
        if (item.getId() == 0) {
            item.definirId(proximoId++);
        }
        itens.put(item.getId(), item);
        gravar();
        return item;
    }

    @Override
    public T buscarPorId(int id) {
        return itens.get(id);
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(itens.values());
    }

    @Override
    public void remover(int id) {
        if (itens.remove(id) != null) {
            gravar();
        }
    }

    // pras filhas avisarem de problema nos arquivos complementares
    protected final void avisar(String mensagem) {
        avisos.add(mensagem);
    }

    // avisos das linhas descartadas, o menu pode mostrar ao iniciar
    public List<String> getAvisos() {
        return new ArrayList<>(avisos);
    }

    private void gravar() {
        List<List<String>> linhas = new ArrayList<>();
        for (T item : itens.values()) {
            linhas.add(paraCampos(item));
        }
        arquivo.escrever(linhas);
        salvarComplementos(itens.values());
    }
}
