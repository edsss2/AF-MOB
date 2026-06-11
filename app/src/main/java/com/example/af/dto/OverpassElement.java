package com.example.af.dto;

public class OverpassElement {

    public double lat;
    public double lon;
    public Tags tags;

    public double distanciaKm;
    public String categoriaExibicao;

    public static class Tags {
        public String name;
    }

    public String getNome() {
        if (tags != null && tags.name != null && !tags.name.isEmpty()) {
            return tags.name;
        }
        return "Local sem nome";
    }
}
