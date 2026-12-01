package br.com.pauta.repository;

import br.com.pauta.exception.ArmazenamentoException;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

// lê e escreve CSV em UTF-8 com ponto e vírgula (o Excel abre direto)
// campo com ; aspas ou quebra de linha vai entre aspas
// e aspas dentro viram aspas duplas
// a primeira linha é o cabeçalho, não volta na leitura
public class ArquivoCsv {

    private static final char SEPARADOR = ';';
    private static final char ASPAS = '"';

    private final Path caminho;
    private final List<String> cabecalho;

    public ArquivoCsv(Path caminho, List<String> cabecalho) {
        this.caminho = caminho;
        this.cabecalho = List.copyOf(cabecalho);
    }

    public Path getCaminho() {
        return caminho;
    }

    // lê as linhas de dados
    // se o arquivo ainda não existe (primeira vez rodando) devolve lista vazia
    public List<List<String>> ler() {
        if (!Files.exists(caminho)) {
            return new ArrayList<>();
        }
        String texto;
        try {
            texto = Files.readString(caminho, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível ler " + caminho.getFileName() + ".", e);
        }
        List<List<String>> registros = interpretar(texto);
        if (!registros.isEmpty()) {
            registros.remove(0); // cabeçalho
        }
        return registros;
    }

    // grava num arquivo temporário e só depois troca pelo de verdade
    // assim, se der erro no meio, o arquivo não fica pela metade
    public void escrever(List<List<String>> linhas) {
        Path temporario = caminho.resolveSibling(caminho.getFileName() + ".tmp");
        try {
            Path pasta = caminho.toAbsolutePath().getParent();
            if (pasta != null) {
                Files.createDirectories(pasta);
            }
            try (BufferedWriter escritor = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                escritor.write(montarLinha(cabecalho));
                for (List<String> campos : linhas) {
                    escritor.write(montarLinha(campos));
                }
            }
            trocar(temporario);
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível gravar " + caminho.getFileName() + ".", e);
        }
    }

    // faz uma cópia do arquivo antes de descartar linhas ruins
    public void guardarCopiaDeSeguranca() {
        if (!Files.exists(caminho)) {
            return;
        }
        try {
            Path copia = caminho.resolveSibling(caminho.getFileName() + ".corrompido");
            Files.copy(caminho, copia, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível copiar " + caminho.getFileName() + ".", e);
        }
    }

    private void trocar(Path temporario) throws IOException {
        try {
            Files.move(temporario, caminho, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, caminho, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static String montarLinha(List<String> campos) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            if (i > 0) {
                linha.append(SEPARADOR);
            }
            linha.append(escapar(campos.get(i)));
        }
        return linha.append('\n').toString();
    }

    private static String escapar(String campo) {
        if (campo == null) {
            return "";
        }
        boolean precisa = campo.indexOf(SEPARADOR) >= 0 || campo.indexOf(ASPAS) >= 0
                || campo.indexOf('\n') >= 0 || campo.indexOf('\r') >= 0;
        if (!precisa) {
            return campo;
        }
        return ASPAS + campo.replace("\"", "\"\"") + ASPAS;
    }

    // anda caractere por caractere controlando se está dentro de aspas
    private List<List<String>> interpretar(String texto) {
        List<List<String>> registros = new ArrayList<>();
        List<String> campos = new ArrayList<>();
        StringBuilder campo = new StringBuilder();
        boolean entreAspas = false;
        boolean linhaTemConteudo = false;
        int inicio = texto.startsWith("﻿") ? 1 : 0; // ignora o BOM que o Excel pode colocar

        for (int i = inicio; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (entreAspas) {
                if (c == ASPAS) {
                    if (i + 1 < texto.length() && texto.charAt(i + 1) == ASPAS) {
                        campo.append(ASPAS);
                        i++;
                    } else {
                        entreAspas = false;
                    }
                } else {
                    campo.append(c);
                }
            } else if (c == ASPAS) {
                entreAspas = true;
                linhaTemConteudo = true;
            } else if (c == SEPARADOR) {
                campos.add(campo.toString());
                campo.setLength(0);
                linhaTemConteudo = true;
            } else if (c == '\n') {
                if (linhaTemConteudo || campo.length() > 0) {
                    campos.add(campo.toString());
                    registros.add(campos);
                }
                campos = new ArrayList<>();
                campo.setLength(0);
                linhaTemConteudo = false;
            } else if (c != '\r') {
                campo.append(c);
            }
        }
        if (entreAspas) {
            throw new ArmazenamentoException("O arquivo " + caminho.getFileName() + " tem aspas sem fechar.");
        }
        if (linhaTemConteudo || campo.length() > 0) {
            campos.add(campo.toString());
            registros.add(campos);
        }
        return registros;
    }
}
