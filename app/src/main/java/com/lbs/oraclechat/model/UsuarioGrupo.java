package com.lbs.oraclechat.model;

import java.io.Serializable;
public class UsuarioGrupo implements Serializable {
    private String id;
    private String idUsuario;
    private String idGrupo;
    private String dataEntrada;
    private String status;

    public UsuarioGrupo() {}

    public UsuarioGrupo(String id, String idUsuario, String idGrupo, String dataEntrada, String status) {
        this.id = id;
        this.idUsuario = idUsuario;
        this.idGrupo = idGrupo;
        this.dataEntrada = dataEntrada;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getIdUsuario() { return idUsuario; }
    public void setIdUsuario(String idUsuario) { this.idUsuario = idUsuario; }
    public String getIdGrupo() { return idGrupo; }
    public void setIdGrupo(String idGrupo) { this.idGrupo = idGrupo; }
    public String getDataEntrada() { return dataEntrada; }
    public void setDataEntrada(String dataEntrada) { this.dataEntrada = dataEntrada; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
