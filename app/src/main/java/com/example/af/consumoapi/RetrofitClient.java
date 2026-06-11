package com.example.af.consumoapi;


import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/";
    private static final String OVERPASS_BASE_URL = "https://overpass-api.de/api/";

    private static Retrofit retrofitNominatim = null;
    private static Retrofit retrofitOverpass = null;

    private static OkHttpClient getHttpClient() {
        HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
        logging.setLevel(HttpLoggingInterceptor.Level.BODY);

        return new OkHttpClient.Builder()
                .addInterceptor(logging)
                .build();
    }

    // Retorna a instância do Retrofit para o Nominatim
    public static Retrofit getNominatimInstance() {
        if (retrofitNominatim == null) {
            retrofitNominatim = new Retrofit.Builder()
                    .baseUrl(NOMINATIM_BASE_URL)
                    .client(getHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitNominatim;
    }

    // Retorna a instância do Retrofit para a Overpass
    public static Retrofit getOverpassInstance() {
        if (retrofitOverpass == null) {
            retrofitOverpass = new Retrofit.Builder()
                    .baseUrl(OVERPASS_BASE_URL)
                    .client(getHttpClient())
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofitOverpass;
    }
}