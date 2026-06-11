package com.example.af.dto;

import com.google.gson.annotations.SerializedName;

public class NominatimResponse {
    @SerializedName("display_name")
    public String enderecoCompleto;
    public AddressDetails address;
}
