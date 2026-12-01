package br.com.pauta.model;

public enum TipoServico {
    TRAFEGO_PAGO("Tráfego pago"),
    SOCIAL_MEDIA("Social media"),
    SITE("Site");

    private final String nome;

    TipoServico(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }
}
