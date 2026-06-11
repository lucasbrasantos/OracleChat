package com.lbs.oraclechat.model;

import java.io.Serializable;

public class ConviteGrupo implements Serializable {

    private String id;
    private String idGrupo;
    private String nomeGrupo;
    private String idRemetente;
    private String nomeRemetente;
    private String texto;

    public ConviteGrupo() {
    }

    public ConviteGrupo(String id, String idGrupo, String nomeGrupo, String idRemetente, String nomeRemetente, String texto) {
        this.id = id;
        this.idGrupo = idGrupo;
        this.nomeGrupo = nomeGrupo;
        this.idRemetente = idRemetente;
        this.nomeRemetente = nomeRemetente;
        this.texto = texto;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(String idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNomeGrupo() {
        return nomeGrupo;
    }

    public void setNomeGrupo(String nomeGrupo) {
        this.nomeGrupo = nomeGrupo;
    }

    public String getIdRemetente() {
        return idRemetente;
    }

    public void setIdRemetente(String idRemetente) {
        this.idRemetente = idRemetente;
    }

    public String getNomeRemetente() {
        return nomeRemetente;
    }

    public void setNomeRemetente(String nomeRemetente) {
        this.nomeRemetente = nomeRemetente;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }
}
