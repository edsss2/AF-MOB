package com.example.af.dto;

import com.google.firebase.firestore.Exclude;

public class PontoSalvo {

    @Exclude
    public String idFirebase;

    public String nome;
    public String categoria;
    public double latitude;
    public double longitude;
    public String observacoes;


    public PontoSalvo() {
    }

    public PontoSalvo(String nome, String categoria, double latitude, double longitude, String observacoes) {
        this.nome = nome;
        this.categoria = categoria;
        this.latitude = latitude;
        this.longitude = longitude;
        this.observacoes = observacoes;
    }
}