package com.lbs.oraclechat.model;

import java.io.Serializable;

public class Usuario implements Serializable {

    private String id;
    private String nome;
    private String apelido;
    private String dataNascimento;
    private String genero;
    private String status;

    public Usuario() {
    }

    public Usuario(String nome, String apelido, String dataNascimento, String genero) {
        this.nome = nome;
        this.apelido = apelido;
        this.dataNascimento = dataNascimento;
        this.genero = genero;
        this.status = "A";
    }

    public Usuario(String id, String nome, String apelido, String dataNascimento, String genero, String status) {
        this.id = id;
        this.nome = nome;
        this.apelido = apelido;
        this.dataNascimento = dataNascimento;
        this.genero = genero;
        this.status = status;
    }

    public String getInitial() {
        if (nome == null || nome.trim().isEmpty()) {
            return "?";
        }
        return String.valueOf(Character.toUpperCase(nome.trim().charAt(0)));
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getApelido() { return apelido; }
    public void setApelido(String apelido) { this.apelido = apelido; }
    public String getDataNascimento() { return dataNascimento; }
    public void setDataNascimento(String dataNascimento) { this.dataNascimento = dataNascimento; }
    public String getGenero() { return genero; }
    public void setGenero(String genero) { this.genero = genero; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
