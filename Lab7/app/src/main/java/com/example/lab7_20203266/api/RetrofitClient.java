package com.example.lab7_20203266.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    // MIENTRAS NO EXISTEN MICROSERVICIOS:
    private static final String BASE_URL = "http://10.0.2.2:8080"; // no importa, no será usado aún

    private static Retrofit instance;

    public static Retrofit getInstance() {
        if (instance == null) {
            instance = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return instance;
    }
}
