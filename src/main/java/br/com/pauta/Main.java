package br.com.pauta;

import br.com.pauta.exception.ArmazenamentoException;
import br.com.pauta.repository.ClienteRepositorio;
import br.com.pauta.repository.ContratoRepositorio;
import br.com.pauta.repository.FaturaRepositorio;
import br.com.pauta.service.ClienteService;
import br.com.pauta.service.ContratoService;
import br.com.pauta.service.FaturamentoService;
import br.com.pauta.service.RelatorioService;
import br.com.pauta.ui.Menu;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

// monta as peças e abre o menu
// ordem importa: contrato precisa dos clientes carregados e fatura precisa dos contratos
public class Main {

    public static void main(String[] args) {
        // pasta dos dados: "dados" ou a que vier no primeiro argumento
        Path pasta = Path.of(args.length > 0 ? args[0] : "dados");
        try {
            prepararPasta(pasta);
            ClienteRepositorio clienteRepositorio = new ClienteRepositorio(pasta);
            ContratoRepositorio contratoRepositorio = new ContratoRepositorio(pasta, clienteRepositorio);
            FaturaRepositorio faturaRepositorio = new FaturaRepositorio(pasta, contratoRepositorio);

            List<String> avisos = new ArrayList<>();
            avisos.addAll(clienteRepositorio.getAvisos());
            avisos.addAll(contratoRepositorio.getAvisos());
            avisos.addAll(faturaRepositorio.getAvisos());
            for (String aviso : avisos) {
                System.out.println("Aviso: " + aviso);
            }

            Menu menu = new Menu(
                    new ClienteService(clienteRepositorio, contratoRepositorio),
                    new ContratoService(contratoRepositorio, clienteRepositorio),
                    new FaturamentoService(contratoRepositorio, faturaRepositorio),
                    new RelatorioService(faturaRepositorio));
            menu.iniciar();
        } catch (ArmazenamentoException e) {
            System.out.println("Não foi possível abrir os dados em " + pasta.toAbsolutePath() + ": " + e.getMessage());
        }
    }

    // na primeira execução (pasta ainda não existe) começa com os dados de exemplo,
    // se a pasta dados-exemplo estiver ao lado; o exemplo em si nunca é alterado
    private static void prepararPasta(Path pasta) {
        Path exemplo = Path.of("dados-exemplo");
        if (Files.exists(pasta) || !Files.isDirectory(exemplo)) {
            return;
        }
        try (Stream<Path> arquivos = Files.list(exemplo)) {
            Files.createDirectories(pasta);
            for (Path arquivo : arquivos.filter(p -> p.toString().endsWith(".csv")).toList()) {
                Files.copy(arquivo, pasta.resolve(arquivo.getFileName()));
            }
            System.out.println("Primeira execução: dados de exemplo copiados para " + pasta + ".");
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível copiar os dados de exemplo.", e);
        }
    }
}
