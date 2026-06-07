package com.lbs.oraclechat.model;

import java.io.Serializable;
public class Publicacao implements Serializable {
    private String id;
    private String idUsuario;
    private String texto;
    private String dataPublicacao;
    private String status;

    public Publicacao() {}

    public Publicacao(String id, String idUsuario, String texto, String dataPublicacao, String status) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.texto = texto;
        this.dataPublicacao = dataPublicacao;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getDataPublicacao() { return dataPublicacao; }
    public void setDataPublicacao(String dataPublicacao) { this.dataPublicacao = dataPublicacao; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
