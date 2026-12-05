package com.nexatech.bodogami.dto.Aluguel;

public class ItemAluguelResponseDto {

    private Integer id;
    private Integer exemplarId;
    private String codigoJogo;
    private Integer jogoId;
    private String nomeJogo;
    private String estadoSaida;
    private String estadoRetorno;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getExemplarId() {
        return exemplarId;
    }

    public void setExemplarId(Integer exemplarId) {
        this.exemplarId = exemplarId;
    }

    public String getCodigoJogo() {
        return codigoJogo;
    }

    public void setCodigoJogo(String codigoJogo) {
        this.codigoJogo = codigoJogo;
    }

    public Integer getJogoId() {
        return jogoId;
    }

    public void setJogoId(Integer jogoId) {
        this.jogoId = jogoId;
    }

    public String getNomeJogo() {
        return nomeJogo;
    }

    public void setNomeJogo(String nomeJogo) {
        this.nomeJogo = nomeJogo;
    }

    public String getEstadoSaida() {
        return estadoSaida;
    }

    public void setEstadoSaida(String estadoSaida) {
        this.estadoSaida = estadoSaida;
    }

    public String getEstadoRetorno() {
        return estadoRetorno;
    }

    public void setEstadoRetorno(String estadoRetorno) {
        this.estadoRetorno = estadoRetorno;
    }
}
