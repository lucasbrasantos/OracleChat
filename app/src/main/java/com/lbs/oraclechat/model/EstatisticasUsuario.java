package com.lbs.oraclechat.model;

import java.io.Serializable;

public class EstatisticasUsuario implements Serializable {

    private int totalPublicacoes;
    private int totalComentarios;
    private int totalCurtidasRecebidas;

    public EstatisticasUsuario() {
    }

    public EstatisticasUsuario(int totalPublicacoes, int totalComentarios, int totalCurtidasRecebidas) {
        this.totalPublicacoes = totalPublicacoes;
        this.totalComentarios = totalComentarios;
        this.totalCurtidasRecebidas = totalCurtidasRecebidas;
    }

    public int getTotalPublicacoes() {
        return totalPublicacoes;
    }

    public void setTotalPublicacoes(int totalPublicacoes) {
        this.totalPublicacoes = totalPublicacoes;
    }

    public int getTotalComentarios() {
        return totalComentarios;
    }

    public void setTotalComentarios(int totalComentarios) {
        this.totalComentarios = totalComentarios;
    }

    public int getTotalCurtidasRecebidas() {
        return totalCurtidasRecebidas;
    }

    public void setTotalCurtidasRecebidas(int totalCurtidasRecebidas) {
        this.totalCurtidasRecebidas = totalCurtidasRecebidas;
    }
}
