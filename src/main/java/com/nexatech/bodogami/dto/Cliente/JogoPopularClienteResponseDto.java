package com.nexatech.bodogami.dto.Cliente;

public class JogoPopularClienteResponseDto {

    private Integer id;
    private String nome;
    private String imagemUrl;
    private String tipoJogo;
    private Integer minJogadores;
    private Integer maxJogadores;
    private Integer idadeMin;
    private Double valorAluguelDiaria;
    private Long totalAlugueis;

    public JogoPopularClienteResponseDto(
            Integer id,
            String nome,
            String imagemUrl,
            String tipoJogo,
            Integer minJogadores,
            Integer maxJogadores,
            Integer idadeMin,
            Double valorAluguelDiaria,
            Long totalAlugueis
    ) {
        this.id = id;
        this.nome = nome;
        this.imagemUrl = imagemUrl;
        this.tipoJogo = tipoJogo;
        this.minJogadores = minJogadores;
        this.maxJogadores = maxJogadores;
        this.idadeMin = idadeMin;
        this.valorAluguelDiaria = valorAluguelDiaria;
        this.totalAlugueis = totalAlugueis;
    }

    public Integer getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public String getTipoJogo() {
        return tipoJogo;
    }

    public Integer getMinJogadores() {
        return minJogadores;
    }

    public Integer getMaxJogadores() {
        return maxJogadores;
    }

    public Integer getIdadeMin() {
        return idadeMin;
    }

    public Double getValorAluguelDiaria() {
        return valorAluguelDiaria;
    }

    public Long getTotalAlugueis() {
        return totalAlugueis;
    }
}