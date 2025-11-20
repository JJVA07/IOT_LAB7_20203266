package com.example.lab7.registroservice.dto;

public class RegistroResponse {
    private boolean exito;
    private String mensaje;

    public RegistroResponse() {}

    public RegistroResponse(boolean exito, String mensaje) {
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
