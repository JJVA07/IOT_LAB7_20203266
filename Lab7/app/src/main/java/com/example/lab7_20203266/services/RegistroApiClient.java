package com.example.lab7_20203266.services;

import androidx.annotation.NonNull;

import com.example.lab7_20203266.api.RespuestaRegistro;
import com.example.lab7_20203266.api.UsuarioRegistro;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RegistroApiClient {

    private static final String BASE_URL = "http://10.0.2.2:8080/";

    private final RegistroService api;

    public RegistroApiClient() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(RegistroService.class);
    }

    public interface RegistroService {
        @retrofit2.http.POST("registro")
        Call<RespuestaRegistro> registrar(@retrofit2.http.Body UsuarioRegistro body);
    }

    public interface ResultCallback {
        void onSuccess();
        void onError(String mensaje);
    }

    public void validarRegistro(String dni, String correo, ResultCallback cb) {

        UsuarioRegistro body = new UsuarioRegistro(dni, correo);

        api.registrar(body).enqueue(new Callback<RespuestaRegistro>() {
            @Override
            public void onResponse(@NonNull Call<RespuestaRegistro> call,
                                   @NonNull Response<RespuestaRegistro> response) {

                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().exito) {
                        cb.onSuccess();
                    } else {
                        cb.onError(response.body().mensaje);
                    }
                } else {
                    String msg = "Error en registro-service (" + response.code() + ")";

                    try {
                        if (response.errorBody() != null) {
                            msg = response.errorBody().string();
                        }
                    } catch (Exception ignored) {}

                    cb.onError(msg);
                }
            }

            @Override
            public void onFailure(@NonNull Call<RespuestaRegistro> call,
                                  @NonNull Throwable t) {
                cb.onError("No se pudo conectar al microservicio: " + t.getMessage());
            }
        });
    }
}
