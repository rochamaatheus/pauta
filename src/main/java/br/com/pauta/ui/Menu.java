package br.com.pauta.ui;

import br.com.pauta.exception.ArmazenamentoException;
import br.com.pauta.exception.RegraDeNegocioException;
import br.com.pauta.model.Cliente;
import br.com.pauta.model.Contrato;
import br.com.pauta.model.Dinheiro;
import br.com.pauta.model.Fatura;
import br.com.pauta.model.Inadimplencia;
import br.com.pauta.model.ItemFatura;
import br.com.pauta.model.Servico;
import br.com.pauta.model.SituacaoFatura;
import br.com.pauta.model.Site;
import br.com.pauta.model.SocialMedia;
import br.com.pauta.model.TrafegoPago;
import br.com.pauta.service.ClienteService;
import br.com.pauta.service.ContratoService;
import br.com.pauta.service.FaturamentoService;
import br.com.pauta.service.RelatorioService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

// menus do terminal
// só pergunta, chama o service e mostra o resultado, as regras ficam nos services e no modelo
public class Menu {

    private final ClienteService clientes;
    private final ContratoService contratos;
    private final FaturamentoService faturamento;
    private final RelatorioService relatorios;
    private final Entrada entrada = new Entrada();

    public Menu(ClienteService clientes, ContratoService contratos, FaturamentoService faturamento,
                RelatorioService relatorios) {
        this.clientes = clientes;
        this.contratos = contratos;
        this.faturamento = faturamento;
        this.relatorios = relatorios;
    }

    public void iniciar() {
        while (true) {
            System.out.println();
            System.out.println("===== PAUTA - Agência de marketing =====");
            System.out.println("1 Clientes");
            System.out.println("2 Contratos");
            System.out.println("3 Faturas");
            System.out.println("4 Relatórios");
            System.out.println("0 Sair");
            switch (entrada.texto("Opção")) {
                case "1":
                    menuClientes();
                    break;
                case "2":
                    menuContratos();
                    break;
                case "3":
                    menuFaturas();
                    break;
                case "4":
                    menuRelatorios();
                    break;
                case "0":
                    System.out.println("Até logo!");
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }

    // ---------- clientes (RF01) ----------

    private void menuClientes() {
        while (true) {
            System.out.println();
            System.out.println("--- Clientes ---");
            System.out.println("1 Cadastrar  2 Listar  3 Buscar  4 Alterar  5 Remover  0 Voltar");
            try {
                switch (entrada.texto("Opção")) {
                    case "1":
                        cadastrarCliente();
                        break;
                    case "2":
                        mostrarClientes(clientes.listar());
                        break;
                    case "3":
                        buscarCliente();
                        break;
                    case "4":
                        alterarCliente();
                        break;
                    case "5":
                        removerCliente();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (RegraDeNegocioException e) {
                System.out.println("Não foi possível: " + e.getMessage());
            } catch (ArmazenamentoException e) {
                System.out.println("Erro nos arquivos: " + e.getMessage());
            }
        }
    }

    private void cadastrarCliente() {
        String nome = entrada.texto("Nome");
        String documento = entrada.texto("CPF ou CNPJ");
        String email = entrada.texto("E-mail (opcional)");
        String telefone = entrada.texto("Telefone (opcional)");
        Cliente cliente = clientes.cadastrar(nome, documento, email, telefone);
        System.out.println("Cliente cadastrado com o código " + cliente.getId() + ".");
    }

    private void buscarCliente() {
        String termo = entrada.texto("Nome ou documento");
        Cliente porDocumento = termo.replaceAll("\\D", "").isEmpty() ? null : clientes.buscarPorDocumento(termo);
        if (porDocumento != null) {
            mostrarClientes(List.of(porDocumento));
        } else {
            mostrarClientes(clientes.buscarPorNome(termo));
        }
    }

    private void alterarCliente() {
        Cliente cliente = clientes.buscar(entrada.inteiro("Código do cliente"));
        System.out.println("Alterando " + cliente + ". Deixe em branco para manter.");
        String nome = entrada.texto("Nome [" + cliente.getNome() + "]");
        String email = entrada.texto("E-mail [" + cliente.getEmail() + "]");
        String telefone = entrada.texto("Telefone [" + cliente.getTelefone() + "]");
        clientes.alterar(cliente.getId(),
                nome.isEmpty() ? cliente.getNome() : nome,
                email.isEmpty() ? cliente.getEmail() : email,
                telefone.isEmpty() ? cliente.getTelefone() : telefone);
        System.out.println("Cliente alterado.");
    }

    private void removerCliente() {
        Cliente cliente = clientes.buscar(entrada.inteiro("Código do cliente"));
        if (entrada.confirmar("Remover " + cliente + "?")) {
            clientes.remover(cliente.getId());
            System.out.println("Cliente removido.");
        }
    }

    private void mostrarClientes(List<Cliente> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum cliente encontrado.");
            return;
        }
        for (Cliente c : lista) {
            System.out.printf("%3d  %-30s %-15s %-25s %s%n",
                    c.getId(), c.getNome(), c.getDocumento(), c.getEmail(), c.getTelefone());
        }
    }

    // ---------- contratos (RF02, RF03, RF04) ----------

    private void menuContratos() {
        while (true) {
            System.out.println();
            System.out.println("--- Contratos ---");
            System.out.println("1 Criar  2 Listar  3 Detalhar  4 Adicionar serviço  5 Remover serviço  6 Encerrar  0 Voltar");
            try {
                switch (entrada.texto("Opção")) {
                    case "1":
                        criarContrato();
                        break;
                    case "2":
                        listarContratos();
                        break;
                    case "3":
                        detalharContrato(contratos.buscar(entrada.inteiro("Código do contrato")));
                        break;
                    case "4":
                        adicionarServico();
                        break;
                    case "5":
                        removerServico();
                        break;
                    case "6":
                        encerrarContrato();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (RegraDeNegocioException e) {
                System.out.println("Não foi possível: " + e.getMessage());
            } catch (ArmazenamentoException e) {
                System.out.println("Erro nos arquivos: " + e.getMessage());
            }
        }
    }

    private void criarContrato() {
        Cliente cliente = clientes.buscar(entrada.inteiro("Código do cliente"));
        System.out.println("Cliente: " + cliente);
        LocalDate inicio = entrada.data("Data de início");
        int dia = entrada.inteiro("Dia de vencimento (1 a 28)");
        System.out.println("Primeiro serviço do contrato:");
        Servico servico = lerServico();
        Contrato contrato = contratos.criar(cliente.getId(), inicio, dia, servico);
        System.out.println("Contrato criado com o código " + contrato.getId() + ".");
        detalharContrato(contrato);
    }

    // pergunta o tipo e monta a subclasse certa
    // quem recebe só vê um Servico (polimorfismo)
    private Servico lerServico() {
        System.out.println("Tipo: 1 Tráfego pago  2 Social media  3 Site");
        String tipo = entrada.texto("Opção");
        if (!tipo.equals("1") && !tipo.equals("2") && !tipo.equals("3")) {
            throw new RegraDeNegocioException("Tipo de serviço inválido.");
        }
        String descricao = entrada.texto("Descrição");
        YearMonth inicio = entrada.mes("Mês de início da cobrança");
        if (tipo.equals("1")) {
            return new TrafegoPago(descricao, inicio,
                    entrada.dinheiro("Verba mensal de anúncios (R$)"),
                    entrada.dinheiro("Percentual da agência sobre a verba (ex: 15)"),
                    entrada.dinheiro("Taxa mínima (R$)"));
        }
        if (tipo.equals("2")) {
            return new SocialMedia(descricao, inicio,
                    entrada.inteiro("Posts por mês"),
                    entrada.dinheiro("Valor por post (R$)"));
        }
        return new Site(descricao, inicio,
                entrada.dinheiro("Valor total do site (R$)"),
                entrada.inteiro("Número de parcelas"));
    }

    private void listarContratos() {
        List<Contrato> lista = contratos.listar();
        if (lista.isEmpty()) {
            System.out.println("Nenhum contrato cadastrado.");
            return;
        }
        YearMonth mes = YearMonth.now();
        for (Contrato c : lista) {
            System.out.printf("%3d  %-30s %-10s %d serviço(s)  valor em %s: %s%n",
                    c.getId(), c.getCliente().getNome(), c.getStatus(), c.getServicos().size(),
                    Entrada.formatar(mes), Entrada.formatar(c.calcularValor(mes)));
        }
    }

    private void detalharContrato(Contrato c) {
        YearMonth mes = YearMonth.now();
        System.out.println("Contrato " + c.getId() + " - " + c.getCliente());
        System.out.println("Início: " + Entrada.formatar(c.getInicio())
                + "   Fim: " + Entrada.formatar(c.getFim())
                + "   Vence todo dia " + c.getDiaVencimento()
                + "   Situação: " + c.getStatus());
        boolean vigente = c.vigenteEm(mes);
        if (vigente) {
            System.out.println("Serviços (valor em " + Entrada.formatar(mes) + "):");
        } else {
            System.out.println("Serviços (contrato fora da vigência em " + Entrada.formatar(mes) + ", não cobra nada):");
        }
        List<Servico> servicos = c.getServicos();
        for (int i = 0; i < servicos.size(); i++) {
            Servico s = servicos.get(i);
            BigDecimal valor = vigente ? s.calcularValor(mes) : Dinheiro.ZERO;
            System.out.printf("  %d) %-45s desde %s  %s%n", i + 1, s, Entrada.formatar(s.getInicioCobranca()),
                    Entrada.formatar(valor));
        }
        System.out.println("  Total do mês: " + Entrada.formatar(c.calcularValor(mes)));
    }

    private void adicionarServico() {
        Contrato contrato = contratos.buscar(entrada.inteiro("Código do contrato"));
        Servico servico = lerServico();
        detalharContrato(contratos.adicionarServico(contrato.getId(), servico));
    }

    private void removerServico() {
        Contrato contrato = contratos.buscar(entrada.inteiro("Código do contrato"));
        detalharContrato(contrato);
        // na tela começa em 1, no Contrato começa em 0
        int numero = entrada.inteiro("Número do serviço a remover");
        detalharContrato(contratos.removerServico(contrato.getId(), numero - 1));
    }

    private void encerrarContrato() {
        Contrato contrato = contratos.buscar(entrada.inteiro("Código do contrato"));
        LocalDate data = entrada.data("Data de encerramento");
        if (entrada.confirmar("Encerrar " + contrato + "?")) {
            contratos.encerrar(contrato.getId(), data);
            System.out.println("Contrato encerrado.");
        }
    }

    // ---------- faturas (RF05, RF06, RF07) ----------

    private void menuFaturas() {
        while (true) {
            System.out.println();
            System.out.println("--- Faturas ---");
            System.out.println("1 Gerar faturas do mês  2 Listar/filtrar  3 Registrar pagamento  4 Detalhar  0 Voltar");
            try {
                switch (entrada.texto("Opção")) {
                    case "1":
                        gerarFaturas();
                        break;
                    case "2":
                        listarFaturas();
                        break;
                    case "3":
                        registrarPagamento();
                        break;
                    case "4":
                        detalharFatura(faturamento.buscar(entrada.inteiro("Código da fatura")));
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (RegraDeNegocioException e) {
                System.out.println("Não foi possível: " + e.getMessage());
            } catch (ArmazenamentoException e) {
                System.out.println("Erro nos arquivos: " + e.getMessage());
            }
        }
    }

    private void gerarFaturas() {
        YearMonth mes = entrada.mes("Mês (competência)");
        List<Fatura> geradas = faturamento.gerarFaturas(mes);
        if (geradas.isEmpty()) {
            System.out.println("Nenhuma fatura nova para " + Entrada.formatar(mes) + ".");
            return;
        }
        System.out.println(geradas.size() + " fatura(s) gerada(s):");
        mostrarFaturas(geradas);
    }

    private void listarFaturas() {
        int clienteId = entrada.inteiroOpcional("Código do cliente (vazio = todos)");
        YearMonth mes = entrada.mesOpcional("Mês");
        System.out.println("Situação: 1 Aberta  2 Atrasada  3 Paga  (vazio = todas)");
        String opcaoSituacao = entrada.texto("Opção");
        SituacaoFatura situacao = null;
        if (opcaoSituacao.equals("1")) {
            situacao = SituacaoFatura.ABERTA;
        } else if (opcaoSituacao.equals("2")) {
            situacao = SituacaoFatura.ATRASADA;
        } else if (opcaoSituacao.equals("3")) {
            situacao = SituacaoFatura.PAGA;
        }
        List<Fatura> lista = faturamento.listar(clienteId, mes, situacao, LocalDate.now());
        if (lista.isEmpty()) {
            System.out.println("Nenhuma fatura encontrada.");
            return;
        }
        mostrarFaturas(lista);
    }

    private void registrarPagamento() {
        Fatura fatura = faturamento.buscar(entrada.inteiro("Código da fatura"));
        LocalDate data = entrada.data("Data do pagamento");
        System.out.println("Valor a pagar em " + Entrada.formatar(data) + ": "
                + Entrada.formatar(fatura.valorAtualizado(data)));
        if (entrada.confirmar("Confirmar pagamento?")) {
            faturamento.registrarPagamento(fatura.getId(), data);
            System.out.println("Pagamento registrado.");
        }
    }

    private void detalharFatura(Fatura f) {
        LocalDate hoje = LocalDate.now();
        System.out.println("Fatura " + f.getId() + " - " + f.getContrato().getCliente()
                + " - competência " + Entrada.formatar(f.getCompetencia()));
        for (ItemFatura item : f.getItens()) {
            System.out.printf("  %-50s %s%n", item.getDescricao(), Entrada.formatar(item.getValor()));
        }
        System.out.println("  Total: " + Entrada.formatar(f.getValor())
                + "   Vencimento: " + Entrada.formatar(f.getVencimento())
                + "   Situação: " + f.situacao(hoje));
        if (f.getPagamento() != null) {
            System.out.println("  Pago em " + Entrada.formatar(f.getPagamento()) + ": "
                    + Entrada.formatar(f.getValorPago()));
        } else if (f.situacao(hoje) == SituacaoFatura.ATRASADA) {
            System.out.println("  Valor hoje, com multa e juros: " + Entrada.formatar(f.valorAtualizado(hoje)));
        }
    }

    private void mostrarFaturas(List<Fatura> lista) {
        LocalDate hoje = LocalDate.now();
        for (Fatura f : lista) {
            System.out.printf("%3d  %-30s %s  vence %s  %12s  %s%n",
                    f.getId(), f.getContrato().getCliente().getNome(), Entrada.formatar(f.getCompetencia()),
                    Entrada.formatar(f.getVencimento()), Entrada.formatar(f.getValor()), f.situacao(hoje));
        }
    }

    // ---------- relatórios (RF08) ----------

    private void menuRelatorios() {
        while (true) {
            System.out.println();
            System.out.println("--- Relatórios ---");
            System.out.println("1 Inadimplência  2 Receita do mês  0 Voltar");
            try {
                switch (entrada.texto("Opção")) {
                    case "1":
                        relatorioInadimplencia();
                        break;
                    case "2":
                        relatorioReceita();
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (RegraDeNegocioException e) {
                System.out.println("Não foi possível: " + e.getMessage());
            } catch (ArmazenamentoException e) {
                System.out.println("Erro nos arquivos: " + e.getMessage());
            }
        }
    }

    private void relatorioInadimplencia() {
        LocalDate hoje = LocalDate.now();
        List<Inadimplencia> lista = relatorios.inadimplencia(hoje);
        if (lista.isEmpty()) {
            System.out.println("Nenhum cliente em atraso.");
            return;
        }
        System.out.println("Clientes em atraso em " + Entrada.formatar(hoje) + " (com multa e juros):");
        for (Inadimplencia i : lista) {
            System.out.printf("  %-30s %d fatura(s)  %s%n", i.getCliente().getNome(), i.getFaturas().size(),
                    Entrada.formatar(i.getTotal(hoje)));
        }
    }

    private void relatorioReceita() {
        YearMonth mes = entrada.mes("Mês (competência)");
        System.out.println("Receita de " + Entrada.formatar(mes) + ":");
        System.out.println("  Faturado: " + Entrada.formatar(relatorios.faturado(mes)));
        System.out.println("  Recebido: " + Entrada.formatar(relatorios.recebido(mes)));
    }
}
