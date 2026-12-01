package br.com.pauta.service;

import br.com.pauta.exception.RegraDeNegocioException;
import br.com.pauta.model.Cliente;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Servico;
import br.com.pauta.repository.ClienteRepositorio;
import br.com.pauta.repository.ContratoRepositorio;
import java.time.LocalDate;
import java.util.List;

// cria e altera contratos
// as regras do próprio contrato (RN03, encerrado não muda) ficam no Contrato,
// aqui é buscar, mandar fazer e salvar no arquivo
public class ContratoService {

    private final ContratoRepositorio contratos;
    private final ClienteRepositorio clientes;

    public ContratoService(ContratoRepositorio contratos, ClienteRepositorio clientes) {
        this.contratos = contratos;
        this.clientes = clientes;
    }

    public Contrato criar(int clienteId, LocalDate inicio, int diaVencimento, Servico primeiroServico) {
        Cliente cliente = clientes.buscarPorId(clienteId);
        if (cliente == null) {
            throw new RegraDeNegocioException("Cliente " + clienteId + " não encontrado.");
        }
        return contratos.salvar(new Contrato(cliente, inicio, diaVencimento, primeiroServico));
    }

    public List<Contrato> listar() {
        return contratos.listar();
    }

    public Contrato buscar(int id) {
        Contrato contrato = contratos.buscarPorId(id);
        if (contrato == null) {
            throw new RegraDeNegocioException("Contrato " + id + " não encontrado.");
        }
        return contrato;
    }

    public Contrato adicionarServico(int contratoId, Servico servico) {
        Contrato contrato = buscar(contratoId);
        contrato.adicionarServico(servico);
        return contratos.salvar(contrato);
    }

    // o índice começa em 0, igual no Contrato
    public Contrato removerServico(int contratoId, int indice) {
        Contrato contrato = buscar(contratoId);
        contrato.removerServico(indice);
        return contratos.salvar(contrato);
    }

    // contrato não é apagado, só encerrado, pra não perder as faturas dele
    public Contrato encerrar(int contratoId, LocalDate data) {
        Contrato contrato = buscar(contratoId);
        contrato.encerrar(data);
        return contratos.salvar(contrato);
    }
}
