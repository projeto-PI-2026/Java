
package com.nexatech.bodogami.dto.Cliente;

import java.util.List;

public class CategoriasClienteResponseDto {

    private List<CategoriaClienteResponseDto> generos;
    private List<CategoriaClienteResponseDto> tiposJogo;

    public CategoriasClienteResponseDto(
            List<CategoriaClienteResponseDto> generos,
            List<CategoriaClienteResponseDto> tiposJogo
    ) {
        this.generos = generos;
        this.tiposJogo = tiposJogo;
    }

    public List<CategoriaClienteResponseDto> getGeneros() {
        return generos;
    }

    public List<CategoriaClienteResponseDto> getTiposJogo() {
        return tiposJogo;
    }
}
