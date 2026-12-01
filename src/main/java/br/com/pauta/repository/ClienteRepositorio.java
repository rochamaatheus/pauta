package br.com.pauta.repository;

import br.com.pauta.model.Cliente;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

// guarda os clientes no clientes.csv
public class ClienteRepositorio extends RepositorioCsv<Cliente> {

    public ClienteRepositorio(Path pasta) {
        super(new ArquivoCsv(pasta.resolve("clientes.csv"),
                List.of("id", "nome", "documento", "email", "telefone")));
        carregar();
    }

    // aceita com ou sem pontuação, devolve null se não achar
    public Cliente buscarPorDocumento(String documento) {
        String digitos = documento == null ? "" : documento.replaceAll("\\D", "");
        for (Cliente cliente : listar()) {
            if (cliente.getDocumento().equals(digitos)) {
                return cliente;
            }
        }
        return null;
    }

    // procura pelo pedaço do nome, sem ligar pra maiúscula
    public List<Cliente> buscarPorNome(String trecho) {
        String procurado = trecho == null ? "" : trecho.trim().toLowerCase();
        List<Cliente> encontrados = new ArrayList<>();
        for (Cliente cliente : listar()) {
            if (cliente.getNome().toLowerCase().contains(procurado)) {
                encontrados.add(cliente);
            }
        }
        return encontrados;
    }

    @Override
    protected List<String> paraCampos(Cliente cliente) {
        return List.of(String.valueOf(cliente.getId()), cliente.getNome(), cliente.getDocumento(),
                cliente.getEmail(), cliente.getTelefone());
    }

    @Override
    protected Cliente deCampos(List<String> campos) {
        Cliente cliente = new Cliente(campos.get(1), campos.get(2), campos.get(3), campos.get(4));
        cliente.definirId(Integer.parseInt(campos.get(0)));
        return cliente;
    }
}
