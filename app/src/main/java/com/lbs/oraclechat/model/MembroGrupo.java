package com.lbs.oraclechat.model;

import java.io.Serializable;

public class MembroGrupo implements Serializable {

    private String idUsuario;
    private String nome;
    private String apelido;
    private String dataEntrada;

    public MembroGrupo() {
    }

    public MembroGrupo(String idUsuario, String nome, String apelido, String dataEntrada) {
        this.idUsuario = idUsuario;
        this.nome = nome;
        this.apelido = apelido;
        this.dataEntrada = dataEntrada;
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(String idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getApelido() {
        return apelido;
    }

    public void setApelido(String apelido) {
        this.apelido = apelido;
    }

    public String getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(String dataEntrada) {
        this.dataEntrada = dataEntrada;
    }
}
