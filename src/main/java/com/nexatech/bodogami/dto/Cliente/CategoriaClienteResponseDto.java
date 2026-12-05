
package com.nexatech.bodogami.dto.Cliente;

public class CategoriaClienteResponseDto {

    private Integer id;
    private String nome;
    private String descricao;

    public CategoriaClienteResponseDto(Integer id, String nome, String descricao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }
}
