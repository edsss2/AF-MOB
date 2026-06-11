package com.example.af.dto;

import com.google.gson.annotations.SerializedName;

public class AddressDetails {
    @SerializedName("road")
    public String rua;
    @SerializedName("suburb")
    public String bairro;
    @SerializedName("city")
    public String cidade;
    @SerializedName("state")
    public String estado;
    @SerializedName("postcode")
    public String cep;
}
