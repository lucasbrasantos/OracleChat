package com.lbs.oraclechat.model;

import java.io.Serializable;
public class AcaoPublicacao implements Serializable {
    private String id;
    private String idUsuario;
    private String idPublicacao;
    private String idAcao;
    private String dataAcao;

    public AcaoPublicacao() {}

    public AcaoPublicacao(String id, String idUsuario, String idPublicacao, String idAcao, String dataAcao) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idPublicacao = idPublicacao;
        this.idAcao = idAcao;
        this.dataAcao = dataAcao;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getIdPublicacao() { return idPublicacao; }
    public void setIdPublicacao(String idPublicacao) { this.idPublicacao = idPublicacao; }
    public String getIdAcao() { return idAcao; }
    public void setIdAcao(String idAcao) { this.idAcao = idAcao; }
    public String getDataAcao() { return dataAcao; }
    public void setDataAcao(String dataAcao) { this.dataAcao = dataAcao; }
}
