package com.example.lab7_20203266.models;

public class Tarea {

    private String id;
    private String titulo;
    private String descripcion;
    private long fechaLimiteMillis;
    private boolean estado;

    public Tarea() {}

    public Tarea(String id, String titulo, String descripcion,
                 long fechaLimiteMillis, boolean estado) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaLimiteMillis = fechaLimiteMillis;
        this.estado = estado;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public long getFechaLimiteMillis() { return fechaLimiteMillis; }
    public void setFechaLimiteMillis(long fechaLimiteMillis) { this.fechaLimiteMillis = fechaLimiteMillis; }

    public boolean isEstado() { return estado; }
    public void setEstado(boolean estado) { this.estado = estado; }
}
