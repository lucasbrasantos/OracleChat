package com.lbs.oraclechat.model;

import java.io.Serializable;

public class Acao implements Serializable {
    private String id;
    private String descricao;
    private byte[] imagem;

    public Acao() {}

    public Acao(String id, String descricao, byte[] imagem) {
        this.id = id;
        this.descricao = descricao;
        this.imagem = imagem;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public byte[] getImagem() { return imagem; }
    public void setImagem(byte[] imagem) { this.imagem = imagem; }
}
