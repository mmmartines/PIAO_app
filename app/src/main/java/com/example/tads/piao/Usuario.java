package com.example.tads.piao;

public class Usuario {
    private int id;
    private String login; //usuário loga com o código
    private String senha;
    private String nome;
    private String tipoCartao;

    public Usuario(int id, String login, String senha, String nome, String tipoCartao){
        this.id = id;
        this.login = login;
        this.senha = senha;
        this.nome = nome;
        this.tipoCartao = tipoCartao;
    }

    public String getTipoCartao() {
        return tipoCartao;
    }

    public String getLogin() {
        return login;
    }

    public String getSenha() {
        return senha;
    }

    public String getNome() {
        return nome;
    }

    public int getId() {
        return id;
    }
}