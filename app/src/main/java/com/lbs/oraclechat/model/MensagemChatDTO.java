package com.lbs.oraclechat.model;

import java.io.Serializable;

public class MensagemChatDTO implements Serializable {

    private String id;
    private String idUsuarioOrigem;
    private String idUsuarioDestino;
    private String texto;
    private String dataMensagem;
    private String status;
    private boolean enviadaPorMim;

    public MensagemChatDTO() {
    }

    public MensagemChatDTO(
            String id,
            String idUsuarioOrigem,
            String idUsuarioDestino,
            String texto,
            String dataMensagem,
            String status,
            boolean enviadaPorMim
    ) {
        this.id = id;
        this.idUsuarioOrigem = idUsuarioOrigem;
        this.idUsuarioDestino = idUsuarioDestino;
        this.texto = texto;
        this.dataMensagem = dataMensagem;
        this.status = status;
        this.enviadaPorMim = enviadaPorMim;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdUsuarioOrigem() {
        return idUsuarioOrigem;
    }

    public void setIdUsuarioOrigem(String idUsuarioOrigem) {
        this.idUsuarioOrigem = idUsuarioOrigem;
    }

    public String getIdUsuarioDestino() {
        return idUsuarioDestino;
    }

    public void setIdUsuarioDestino(String idUsuarioDestino) {
        this.idUsuarioDestino = idUsuarioDestino;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getDataMensagem() {
        return dataMensagem;
    }

    public void setDataMensagem(String dataMensagem) {
        this.dataMensagem = dataMensagem;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isEnviadaPorMim() {
        return enviadaPorMim;
    }

    public void setEnviadaPorMim(boolean enviadaPorMim) {
        this.enviadaPorMim = enviadaPorMim;
    }
}
