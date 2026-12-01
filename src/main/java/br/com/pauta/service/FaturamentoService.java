package br.com.pauta.service;

import br.com.pauta.exception.RegraDeNegocioException;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.SituacaoFatura;
import br.com.pauta.repository.ContratoRepositorio;
import br.com.pauta.repository.FaturaRepositorio;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

// gera as faturas do mês, registra pagamento e filtra faturas
public class FaturamentoService {

    private final ContratoRepositorio contratos;
    private final FaturaRepositorio faturas;

    public FaturamentoService(ContratoRepositorio contratos, FaturaRepositorio faturas) {
        this.contratos = contratos;
        this.faturas = faturas;
    }

    // RN08: uma fatura por contrato no mês
    // pula contrato fora da vigência, sem valor no mês ou que já tem fatura,
    // então pode rodar de novo no mesmo mês sem duplicar
    public List<Fatura> gerarFaturas(YearMonth competencia) {
        List<Fatura> geradas = new ArrayList<>();
        for (Contrato contrato : contratos.listar()) {
            if (!contrato.vigenteEm(competencia)
                    || contrato.calcularValor(competencia).signum() == 0
                    || faturas.buscarPorContratoECompetencia(contrato, competencia) != null) {
                continue;
            }
            geradas.add(faturas.salvar(Fatura.gerar(contrato, competencia)));
        }
        return geradas;
    }

    // RN06 e RN11: a Fatura calcula multa e juros e não deixa pagar duas vezes
    public Fatura registrarPagamento(int faturaId, LocalDate data) {
        Fatura fatura = buscar(faturaId);
        if (data.isBefore(fatura.getCompetencia().atDay(1))) {
            throw new RegraDeNegocioException("O pagamento não pode ser antes do mês da fatura.");
        }
        fatura.registrarPagamento(data);
        return faturas.salvar(fatura);
    }

    public Fatura buscar(int id) {
        Fatura fatura = faturas.buscarPorId(id);
        if (fatura == null) {
            throw new RegraDeNegocioException("Fatura " + id + " não encontrada.");
        }
        return fatura;
    }

    // RF07: cada filtro vazio (0 ou null) não filtra nada
    // a situação depende do dia de hoje (aberta vira atrasada depois do vencimento)
    public List<Fatura> listar(int clienteId, YearMonth competencia, SituacaoFatura situacao, LocalDate hoje) {
        List<Fatura> encontradas = new ArrayList<>();
        for (Fatura fatura : faturas.listar()) {
            if (clienteId != 0 && fatura.getContrato().getCliente().getId() != clienteId) {
                continue;
            }
            if (competencia != null && !fatura.getCompetencia().equals(competencia)) {
                continue;
            }
            if (situacao != null && fatura.situacao(hoje) != situacao) {
                continue;
            }
            encontradas.add(fatura);
        }
        return encontradas;
    }
}
