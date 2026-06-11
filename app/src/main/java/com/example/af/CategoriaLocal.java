package com.example.af;

public enum CategoriaLocal {

    FARMACIA("Farmácia", "[\"amenity\"=\"pharmacy\"]"),
    HOSPITAL("Hospital", "[\"amenity\"=\"hospital\"]"),
    ESCOLA("Escola", "[\"amenity\"=\"school\"]"),
    RESTAURANTE("Restaurante", "[\"amenity\"=\"restaurant\"]"),
    PRACA("Praça", "[\"leisure\"=\"park\"]"),
    MERCADO("Mercado", "[\"shop\"=\"supermarket\"]");

    private final String nomeExibicao;
    private final String tagOverpass;

    CategoriaLocal(String nomeExibicao, String tagOverpass) {
        this.nomeExibicao = nomeExibicao;
        this.tagOverpass = tagOverpass;
    }

    public String getTagOverpass() {
        return tagOverpass;
    }

    public String getNomeExibicao() {
        return nomeExibicao;
    }

    // A mágica para o Spinner do Android:
    // Quando o Android tentar desenhar a lista, ele vai chamar isso aqui
    @Override
    public String toString() {
        return nomeExibicao;
    }
}
