package br.com.pauta.model;

import br.com.pauta.exception.RegraDeNegocioException;

// empresa ou pessoa que contrata a agência
public class Cliente extends Entidade {

    private String nome;
    private final String documento;
    private String email;
    private String telefone;

    public Cliente(String nome, String documento, String email, String telefone) {
        this.nome = exigirTexto(nome, "O nome");
        this.documento = normalizarDocumento(documento);
        this.email = textoOpcional(email);
        this.telefone = textoOpcional(telefone);
    }

    // RN01: documento com 11 (CPF) ou 14 (CNPJ) dígitos
    // ponto, traço e barra são ignorados
    public static String normalizarDocumento(String documento) {
        String digitos = documento == null ? "" : documento.replaceAll("\\D", "");
        if (digitos.length() != 11 && digitos.length() != 14) {
            throw new RegraDeNegocioException("O documento deve ter 11 (CPF) ou 14 (CNPJ) dígitos.");
        }
        return digitos;
    }

    // o documento identifica o cliente então não muda
    public void atualizar(String nome, String email, String telefone) {
        this.nome = exigirTexto(nome, "O nome");
        this.email = textoOpcional(email);
        this.telefone = textoOpcional(telefone);
    }

    private static String textoOpcional(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public String getNome() {
        return nome;
    }

    public String getDocumento() {
        return documento;
    }

    public String getEmail() {
        return email;
    }

    public String getTelefone() {
        return telefone;
    }

    @Override
    public String toString() {
        return nome + " (" + documento + ")";
    }
}
