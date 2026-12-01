package br.com.pauta.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.pauta.exception.ArmazenamentoException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ArquivoCsvTest {

    @TempDir
    Path pasta;

    @Test
    void arquivoInexistenteDevolveListaVazia() {
        ArquivoCsv csv = new ArquivoCsv(pasta.resolve("nada.csv"), List.of("a", "b"));
        assertTrue(csv.ler().isEmpty());
    }

    @Test
    void escapaSeparadorAspasEQuebraDeLinha() {
        ArquivoCsv csv = new ArquivoCsv(pasta.resolve("t.csv"), List.of("a", "b"));
        List<List<String>> linhas = List.of(
                List.of("1", "texto; com ponto e vírgula"),
                List.of("2", "ele disse \"oi\""),
                List.of("3", "duas\nlinhas"),
                List.of("4", "acentuação ção"));
        csv.escrever(linhas);
        assertEquals(linhas, csv.ler());
    }

    @Test
    void naoDeixaArquivoTemporarioPraTras() throws IOException {
        ArquivoCsv csv = new ArquivoCsv(pasta.resolve("t.csv"), List.of("a"));
        csv.escrever(List.of(List.of("1")));
        csv.escrever(List.of(List.of("2")));
        try (var arquivos = Files.list(pasta)) {
            assertEquals(1, arquivos.count());
        }
    }

    @Test
    void aceitaFimDeLinhaDoWindowsEBom() throws IOException {
        Path arquivo = pasta.resolve("w.csv");
        Files.writeString(arquivo, "﻿a;b\r\n1;2\r\n3;4\r\n", StandardCharsets.UTF_8);
        List<List<String>> lido = new ArquivoCsv(arquivo, List.of("a", "b")).ler();
        assertEquals(List.of(List.of("1", "2"), List.of("3", "4")), lido);
    }

    @Test
    void aspasSemFecharViramErroClaro() throws IOException {
        Path arquivo = pasta.resolve("x.csv");
        Files.writeString(arquivo, "a;b\n1;\"aberto\n", StandardCharsets.UTF_8);
        assertThrows(ArmazenamentoException.class, () -> new ArquivoCsv(arquivo, List.of("a", "b")).ler());
    }
}
