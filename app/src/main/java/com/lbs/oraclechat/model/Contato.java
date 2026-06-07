package com.lbs.oraclechat.model;

import java.io.Serializable;

public class Contato implements Serializable {
    private String id;
    private String idUsuario;
    private String tipo;

    public Contato() {}

    public Contato(String id, String idUsuario, String tipo) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.tipo = tipo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}
