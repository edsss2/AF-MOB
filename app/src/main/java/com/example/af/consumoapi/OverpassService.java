package com.example.af.consumoapi;

import com.example.af.dto.OverpassResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

public interface OverpassService {
    @Headers({
            "User-Agent: MeuAppLocaisProximos/",
            "Accept: application/json"
    })
    @GET("interpreter")
    Call<OverpassResponse> buscarLocais(@Query("data") String queryQL);
}