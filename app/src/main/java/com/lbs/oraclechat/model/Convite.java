package com.lbs.oraclechat.model;

import java.io.Serializable;
public class Convite implements Serializable {
    private String id;
    private String idUsuario;
    private String idUsuarioConvidado;
    private String texto;
    private String tipo;
    private String dataConvite;

    public Convite() {}

    public Convite(String id, String idUsuario, String idUsuarioConvidado, String texto, String tipo, String dataConvite) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idUsuarioConvidado = idUsuarioConvidado;
        this.texto = texto;
        this.tipo = tipo;
        this.dataConvite = dataConvite;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getIdUsuarioConvidado() { return idUsuarioConvidado; }
    public void setIdUsuarioConvidado(String idUsuarioConvidado) { this.idUsuarioConvidado = idUsuarioConvidado; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getDataConvite() { return dataConvite; }
    public void setDataConvite(String dataConvite) { this.dataConvite = dataConvite; }
}
