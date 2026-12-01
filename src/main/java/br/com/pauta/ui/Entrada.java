package br.com.pauta.ui;

import java.io.Console;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Scanner;

// lê o que o usuário digita no terminal
// se digitar errado pergunta de novo, assim o menu não precisa tratar isso
public class Entrada {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MM/yyyy");

    private final Scanner scanner;

    public Entrada() {
        // no Windows o terminal não usa UTF-8, então lê com a codificação dele (por causa dos acentos)
        Console console = System.console();
        Charset charset = console != null ? console.charset() : Charset.defaultCharset();
        this.scanner = new Scanner(System.in, charset);
    }

    public String texto(String pergunta) {
        System.out.print(pergunta + ": ");
        if (!scanner.hasNextLine()) {
            // a entrada acabou (Ctrl+Z no Windows): tudo já foi salvo a cada alteração, então só encerra
            System.out.println();
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    public int inteiro(String pergunta) {
        while (true) {
            String valor = texto(pergunta);
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    // vazio vale 0, usado nos filtros ("0 = todos")
    public int inteiroOpcional(String pergunta) {
        while (true) {
            String valor = texto(pergunta);
            if (valor.isEmpty()) {
                return 0;
            }
            try {
                return Integer.parseInt(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro ou deixe em branco.");
            }
        }
    }

    // aceita 1500, 1500.50, 1500,50 e 1.500,50
    public BigDecimal dinheiro(String pergunta) {
        while (true) {
            String valor = texto(pergunta);
            if (valor.contains(",")) {
                valor = valor.replace(".", "").replace(",", ".");
            }
            try {
                return new BigDecimal(valor);
            } catch (NumberFormatException e) {
                System.out.println("Digite um valor, por exemplo 1500,00.");
            }
        }
    }

    // vazio vale a data de hoje
    public LocalDate data(String pergunta) {
        while (true) {
            String valor = texto(pergunta + " (dd/mm/aaaa, vazio = hoje)");
            if (valor.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(valor, DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use dd/mm/aaaa, por exemplo 05/12/2026.");
            }
        }
    }

    // vazio vale o mês atual
    public YearMonth mes(String pergunta) {
        while (true) {
            String valor = texto(pergunta + " (mm/aaaa, vazio = mês atual)");
            if (valor.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(valor, MES);
            } catch (DateTimeParseException e) {
                System.out.println("Mês inválido. Use mm/aaaa, por exemplo 12/2026.");
            }
        }
    }

    // para filtros: vazio quer dizer "sem filtro" e devolve null
    public YearMonth mesOpcional(String pergunta) {
        while (true) {
            String valor = texto(pergunta + " (mm/aaaa, vazio = todos)");
            if (valor.isEmpty()) {
                return null;
            }
            try {
                return YearMonth.parse(valor, MES);
            } catch (DateTimeParseException e) {
                System.out.println("Mês inválido. Use mm/aaaa, por exemplo 12/2026.");
            }
        }
    }

    public boolean confirmar(String pergunta) {
        return texto(pergunta + " (s/n)").equalsIgnoreCase("s");
    }

    public static String formatar(LocalDate data) {
        return data == null ? "-" : data.format(DATA);
    }

    public static String formatar(YearMonth mes) {
        return mes.format(MES);
    }

    // R$ 1.234,56
    public static String formatar(BigDecimal valor) {
        return String.format(Locale.of("pt", "BR"), "R$ %,.2f", valor);
    }
}
