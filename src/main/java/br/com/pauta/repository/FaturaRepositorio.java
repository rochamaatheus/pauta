package br.com.pauta.repository;

import br.com.pauta.model.Contrato;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.ItemFatura;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// guarda as faturas no faturas.csv e os itens no itens_fatura.csv
public class FaturaRepositorio extends RepositorioCsv<Fatura> {

    private final ContratoRepositorio contratos;
    private final ArquivoCsv arquivoItens;
    private final Map<Integer, List<ItemFatura>> itensPorFatura = new HashMap<>();

    public FaturaRepositorio(Path pasta, ContratoRepositorio contratos) {
        super(new ArquivoCsv(pasta.resolve("faturas.csv"),
                List.of("id", "contrato_id", "competencia", "vencimento", "pagamento", "valor_pago")));
        this.contratos = contratos;
        this.arquivoItens = new ArquivoCsv(pasta.resolve("itens_fatura.csv"),
                List.of("fatura_id", "descricao", "valor"));
        carregarItens();
        carregar();
    }

    // fatura do contrato naquele mês, ou null (RN08: só pode ter uma)
    public Fatura buscarPorContratoECompetencia(Contrato contrato, YearMonth competencia) {
        for (Fatura fatura : listar()) {
            if (fatura.getContrato().getId() == contrato.getId()
                    && fatura.getCompetencia().equals(competencia)) {
                return fatura;
            }
        }
        return null;
    }

    @Override
    protected List<String> paraCampos(Fatura fatura) {
        return List.of(String.valueOf(fatura.getId()), String.valueOf(fatura.getContrato().getId()),
                fatura.getCompetencia().toString(), fatura.getVencimento().toString(),
                fatura.getPagamento() == null ? "" : fatura.getPagamento().toString(),
                fatura.getValorPago() == null ? "" : fatura.getValorPago().toPlainString());
    }

    @Override
    protected Fatura deCampos(List<String> campos) {
        int id = Integer.parseInt(campos.get(0));
        Contrato contrato = contratos.buscarPorId(Integer.parseInt(campos.get(1)));
        if (contrato == null) {
            throw new IllegalArgumentException("contrato " + campos.get(1) + " não existe");
        }
        List<ItemFatura> itens = itensPorFatura.getOrDefault(id, new ArrayList<>());
        LocalDate pagamento = campos.get(4).isEmpty() ? null : LocalDate.parse(campos.get(4));
        BigDecimal valorPago = campos.get(5).isEmpty() ? null : new BigDecimal(campos.get(5));
        Fatura fatura = new Fatura(contrato, YearMonth.parse(campos.get(2)), LocalDate.parse(campos.get(3)),
                itens, pagamento, valorPago);
        fatura.definirId(id);
        return fatura;
    }

    @Override
    protected void salvarComplementos(Collection<Fatura> faturas) {
        List<List<String>> linhas = new ArrayList<>();
        for (Fatura fatura : faturas) {
            for (ItemFatura item : fatura.getItens()) {
                linhas.add(List.of(String.valueOf(fatura.getId()), item.getDescricao(),
                        item.getValor().toPlainString()));
            }
        }
        arquivoItens.escrever(linhas);
    }

    private void carregarItens() {
        int numeroDaLinha = 1;
        boolean houveErro = false;
        for (List<String> campos : arquivoItens.ler()) {
            numeroDaLinha++;
            try {
                int faturaId = Integer.parseInt(campos.get(0));
                ItemFatura item = new ItemFatura(campos.get(1), new BigDecimal(campos.get(2)));
                List<ItemFatura> daFatura = itensPorFatura.get(faturaId);
                if (daFatura == null) {
                    daFatura = new ArrayList<>();
                    itensPorFatura.put(faturaId, daFatura);
                }
                daFatura.add(item);
            } catch (RuntimeException e) {
                houveErro = true;
                avisar(arquivoItens.getCaminho().getFileName() + ", linha " + numeroDaLinha
                        + ": ignorada (" + e.getMessage() + ")");
            }
        }
        if (houveErro) {
            arquivoItens.guardarCopiaDeSeguranca();
        }
    }
}
