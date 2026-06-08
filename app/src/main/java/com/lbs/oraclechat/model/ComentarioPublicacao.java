package com.lbs.oraclechat.model;

import java.io.Serializable;
public class ComentarioPublicacao implements Serializable {
    private String id;
    private String idPublicacao;
    private String idUsuario;
    private String texto;
    private String dataComentario;
    private String autorNome;
    private String autorApelido;

    public ComentarioPublicacao() {}

    public ComentarioPublicacao(String id, String idPublicacao, String idUsuario, String texto, String dataComentario) {
        this.id = id;
        this.idPublicacao = idPublicacao;
        this.idUsuario = idUsuario;
        this.texto = texto;
        this.dataComentario = dataComentario;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdPublicacao() { return idPublicacao; }
    public void setIdPublicacao(String idPublicacao) { this.idPublicacao = idPublicacao; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getDataComentario() { return dataComentario; }
    public void setDataComentario(String dataComentario) { this.dataComentario = dataComentario; }
    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }
    public String getAutorApelido() { return autorApelido; }
    public void setAutorApelido(String autorApelido) { this.autorApelido = autorApelido; }
}
