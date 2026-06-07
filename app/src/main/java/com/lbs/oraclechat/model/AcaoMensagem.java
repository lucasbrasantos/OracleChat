package com.lbs.oraclechat.model;

import java.io.Serializable;
public class AcaoMensagem implements Serializable {
    private String id;
    private String idAcao;
    private String idMensagem;
    private String dataAcao;

    public AcaoMensagem() {}

    public AcaoMensagem(String id, String idAcao, String idMensagem, String dataAcao) {
        this.id = id;
        this.idAcao = idAcao;
        this.idMensagem = idMensagem;
        this.dataAcao = dataAcao;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdAcao() { return idAcao; }
    public void setIdAcao(String idAcao) { this.idAcao = idAcao; }
    public String getIdMensagem() { return idMensagem; }
    public void setIdMensagem(String idMensagem) { this.idMensagem = idMensagem; }
    public String getDataAcao() { return dataAcao; }
    public void setDataAcao(String dataAcao) { this.dataAcao = dataAcao; }
}
