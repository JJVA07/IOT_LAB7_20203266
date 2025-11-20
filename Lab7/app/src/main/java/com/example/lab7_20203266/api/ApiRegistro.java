package com.example.lab7_20203266.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiRegistro {

    @POST("/registro")
    Call<RespuestaRegistro> registrar(@Body UsuarioRegistro body);
}
