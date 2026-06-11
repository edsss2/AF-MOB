package com.example.af.consumoapi;

import com.example.af.dto.NominatimResponse;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;
import retrofit2.http.Query;

public interface NominatimService {

    @Headers("User-Agent: MeuAppLocaisProximos/")
    @GET("reverse?format=jsonv2&zoom=16&countrycodes=br")
    Call<NominatimResponse> buscarCoordenadas(
            @Query("lat") double latitude,
            @Query("lon") double longitude
    );
}
