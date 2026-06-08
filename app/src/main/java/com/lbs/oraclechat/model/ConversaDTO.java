package com.lbs.oraclechat.model;

import java.io.Serializable;

public class ConversaDTO implements Serializable {

    private String idContato;
    private String nome;
    private String apelido;
    private String ultimaMensagem;
    private String ultimaData;

    public ConversaDTO() {
    }

    public ConversaDTO(String idContato, String nome, String apelido, String ultimaMensagem, String ultimaData) {
        this.idContato = idContato;
        this.nome = nome;
        this.apelido = apelido;
        this.ultimaMensagem = ultimaMensagem;
        this.ultimaData = ultimaData;
    }

    public String getIdContato() {
        return idContato;
    }

    public void setIdContato(String idContato) {
        this.idContato = idContato;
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

    public String getUltimaMensagem() {
        return ultimaMensagem;
    }

    public void setUltimaMensagem(String ultimaMensagem) {
        this.ultimaMensagem = ultimaMensagem;
    }

    public String getUltimaData() {
        return ultimaData;
    }

    public void setUltimaData(String ultimaData) {
        this.ultimaData = ultimaData;
    }
}
