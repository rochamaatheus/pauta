package br.com.pauta.service;

import br.com.pauta.exception.RegraDeNegocioException;
import br.com.pauta.model.Cliente;
import br.com.pauta.repository.ClienteRepositorio;
import br.com.pauta.repository.ContratoRepositorio;
import java.util.List;

// regras de clientes que dependem dos dados já salvos
// (documento único e não remover quem tem contrato)
public class ClienteService {

    private final ClienteRepositorio clientes;
    private final ContratoRepositorio contratos;

    public ClienteService(ClienteRepositorio clientes, ContratoRepositorio contratos) {
        this.clientes = clientes;
        this.contratos = contratos;
    }

    // RN01: o Cliente valida o formato, aqui confere se o documento já existe
    public Cliente cadastrar(String nome, String documento, String email, String telefone) {
        Cliente novo = new Cliente(nome, documento, email, telefone);
        if (clientes.buscarPorDocumento(novo.getDocumento()) != null) {
            throw new RegraDeNegocioException("Já existe um cliente com o documento " + novo.getDocumento() + ".");
        }
        return clientes.salvar(novo);
    }

    public List<Cliente> listar() {
        return clientes.listar();
    }

    public List<Cliente> buscarPorNome(String trecho) {
        return clientes.buscarPorNome(trecho);
    }

    public Cliente buscarPorDocumento(String documento) {
        return clientes.buscarPorDocumento(documento);
    }

    // não devolve null: se não achar já avisa o usuário
    public Cliente buscar(int id) {
        Cliente cliente = clientes.buscarPorId(id);
        if (cliente == null) {
            throw new RegraDeNegocioException("Cliente " + id + " não encontrado.");
        }
        return cliente;
    }

    public Cliente alterar(int id, String nome, String email, String telefone) {
        Cliente cliente = buscar(id);
        cliente.atualizar(nome, email, telefone);
        return clientes.salvar(cliente);
    }

    // RN02: cliente com contrato (mesmo encerrado) não sai,
    // senão o contrato e as faturas dele perdem o dono no arquivo
    public void remover(int id) {
        Cliente cliente = buscar(id);
        if (!contratos.listarPorCliente(cliente).isEmpty()) {
            throw new RegraDeNegocioException("O cliente tem contrato e não pode ser removido.");
        }
        clientes.remover(id);
    }
}
