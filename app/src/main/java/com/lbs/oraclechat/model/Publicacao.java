package com.lbs.oraclechat.model;

import java.io.Serializable;
public class Publicacao implements Serializable {
    private String id;
    private String idUsuario;
    private String texto;
    private String dataPublicacao;
    private String status;
    private String autorNome;
    private String autorApelido;
    private int totalCurtidas;
    private int totalComentarios;
    private boolean curtido;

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
    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }
    public String getAutorApelido() { return autorApelido; }
    public void setAutorApelido(String autorApelido) { this.autorApelido = autorApelido; }
    public int getTotalCurtidas() { return totalCurtidas; }
    public void setTotalCurtidas(int totalCurtidas) { this.totalCurtidas = totalCurtidas; }
    public int getTotalComentarios() { return totalComentarios; }
    public void setTotalComentarios(int totalComentarios) { this.totalComentarios = totalComentarios; }
    public boolean isCurtido() { return curtido; }
    public void setCurtido(boolean curtido) { this.curtido = curtido; }
}
