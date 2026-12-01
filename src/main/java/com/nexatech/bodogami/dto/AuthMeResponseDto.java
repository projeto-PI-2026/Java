package com.nexatech.bodogami.dto;

public class AuthMeResponseDto {

    private Integer id;
    private String nome;
    private String email;
    private String tipo;
    private String cargo;

    public AuthMeResponseDto(Integer id, String nome, String email, String tipo, String cargo) {
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.tipo = tipo;
        this.cargo = cargo;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getTipo() {
        return tipo;
    }

    public String getCargo() {
        return cargo;
    }
}
