package br.com.pauta.repository;

import br.com.pauta.model.Cliente;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Servico;
import br.com.pauta.model.SocialMedia;
import br.com.pauta.model.Site;
import br.com.pauta.model.StatusContrato;
import br.com.pauta.model.TipoServico;
import br.com.pauta.model.TrafegoPago;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// guarda os contratos no contratos.csv e os serviços no servicos.csv
// o contrato aponta pro cliente pelo id
// cada linha de serviço aponta pro contrato e tem o tipo,
// que diz qual subclasse de Servico montar
public class ContratoRepositorio extends RepositorioCsv<Contrato> {

    private final ClienteRepositorio clientes;
    private final ArquivoCsv arquivoServicos;
    private final Map<Integer, List<Servico>> servicosPorContrato = new HashMap<>();

    public ContratoRepositorio(Path pasta, ClienteRepositorio clientes) {
        super(new ArquivoCsv(pasta.resolve("contratos.csv"),
                List.of("id", "cliente_id", "inicio", "fim", "dia_vencimento", "status")));
        this.clientes = clientes;
        this.arquivoServicos = new ArquivoCsv(pasta.resolve("servicos.csv"), List.of(
                "contrato_id", "tipo", "descricao", "inicio_cobranca", "parametro1", "parametro2", "parametro3"));
        carregarServicos();
        carregar();
    }

    // contratos de um cliente, serve pra não deixar remover quem tem contrato
    public List<Contrato> listarPorCliente(Cliente cliente) {
        List<Contrato> doCliente = new ArrayList<>();
        for (Contrato contrato : listar()) {
            if (contrato.getCliente().getId() == cliente.getId()) {
                doCliente.add(contrato);
            }
        }
        return doCliente;
    }

    @Override
    protected List<String> paraCampos(Contrato contrato) {
        return List.of(String.valueOf(contrato.getId()), String.valueOf(contrato.getCliente().getId()),
                contrato.getInicio().toString(), textoOuVazio(contrato.getFim()),
                String.valueOf(contrato.getDiaVencimento()), contrato.getStatus().name());
    }

    @Override
    protected Contrato deCampos(List<String> campos) {
        int id = Integer.parseInt(campos.get(0));
        Cliente cliente = clientes.buscarPorId(Integer.parseInt(campos.get(1)));
        if (cliente == null) {
            throw new IllegalArgumentException("cliente " + campos.get(1) + " não existe");
        }
        LocalDate fim = campos.get(3).isEmpty() ? null : LocalDate.parse(campos.get(3));
        List<Servico> servicos = servicosPorContrato.getOrDefault(id, new ArrayList<>());
        Contrato contrato = new Contrato(cliente, LocalDate.parse(campos.get(2)),
                Integer.parseInt(campos.get(4)), fim, StatusContrato.valueOf(campos.get(5)), servicos);
        contrato.definirId(id);
        return contrato;
    }

    @Override
    protected void salvarComplementos(Collection<Contrato> contratos) {
        List<List<String>> linhas = new ArrayList<>();
        for (Contrato contrato : contratos) {
            for (Servico servico : contrato.getServicos()) {
                linhas.add(servicoParaCampos(contrato.getId(), servico));
            }
        }
        arquivoServicos.escrever(linhas);
    }

    private void carregarServicos() {
        int numeroDaLinha = 1;
        boolean houveErro = false;
        for (List<String> campos : arquivoServicos.ler()) {
            numeroDaLinha++;
            try {
                int contratoId = Integer.parseInt(campos.get(0));
                Servico servico = servicoDeCampos(campos);
                List<Servico> doContrato = servicosPorContrato.get(contratoId);
                if (doContrato == null) {
                    doContrato = new ArrayList<>();
                    servicosPorContrato.put(contratoId, doContrato);
                }
                doContrato.add(servico);
            } catch (RuntimeException e) {
                houveErro = true;
                avisar(arquivoServicos.getCaminho().getFileName() + ", linha " + numeroDaLinha
                        + ": ignorada (" + e.getMessage() + ")");
            }
        }
        if (houveErro) {
            arquivoServicos.guardarCopiaDeSeguranca();
        }
    }

    private List<String> servicoParaCampos(int contratoId, Servico servico) {
        String parametro1 = "";
        String parametro2 = "";
        String parametro3 = "";
        // cada tipo guarda os seus próprios dados, por isso o cast depois de olhar o tipo
        switch (servico.getTipo()) {
            case TRAFEGO_PAGO:
                TrafegoPago trafego = (TrafegoPago) servico;
                parametro1 = trafego.getVerbaMensal().toPlainString();
                parametro2 = trafego.getPercentual().toPlainString();
                parametro3 = trafego.getTaxaMinima().toPlainString();
                break;
            case SOCIAL_MEDIA:
                SocialMedia social = (SocialMedia) servico;
                parametro1 = String.valueOf(social.getPostsPorMes());
                parametro2 = social.getValorPorPost().toPlainString();
                break;
            case SITE:
                Site site = (Site) servico;
                parametro1 = site.getValorTotal().toPlainString();
                parametro2 = String.valueOf(site.getParcelas());
                break;
        }
        return List.of(String.valueOf(contratoId), servico.getTipo().name(), servico.getDescricao(),
                servico.getInicioCobranca().toString(), parametro1, parametro2, parametro3);
    }

    private Servico servicoDeCampos(List<String> campos) {
        TipoServico tipo = TipoServico.valueOf(campos.get(1));
        String descricao = campos.get(2);
        YearMonth inicio = YearMonth.parse(campos.get(3));
        // o tipo gravado no arquivo diz qual subclasse criar
        if (tipo == TipoServico.TRAFEGO_PAGO) {
            return new TrafegoPago(descricao, inicio, new BigDecimal(campos.get(4)),
                    new BigDecimal(campos.get(5)), new BigDecimal(campos.get(6)));
        }
        if (tipo == TipoServico.SOCIAL_MEDIA) {
            return new SocialMedia(descricao, inicio, Integer.parseInt(campos.get(4)),
                    new BigDecimal(campos.get(5)));
        }
        return new Site(descricao, inicio, new BigDecimal(campos.get(4)),
                Integer.parseInt(campos.get(5)));
    }

    private static String textoOuVazio(LocalDate data) {
        return data == null ? "" : data.toString();
    }
}
