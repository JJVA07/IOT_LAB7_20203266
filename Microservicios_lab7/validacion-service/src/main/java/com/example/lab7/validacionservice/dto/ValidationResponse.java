package com.example.lab7.validacionservice.dto;

public class ValidationResponse {

    private boolean exito;
    private String mensaje;

    public ValidationResponse() {}

    public ValidationResponse(boolean exito, String mensaje) {
        this.exito = exito;
        this.mensaje = mensaje;
    }

    public boolean isExito() {
        return exito;
    }

    public String getMensaje() {
        return mensaje;
    }
}
