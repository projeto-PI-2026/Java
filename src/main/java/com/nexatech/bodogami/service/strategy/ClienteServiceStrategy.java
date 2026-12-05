package com.nexatech.bodogami.service.strategy;
import com.nexatech.bodogami.dto.Cliente.*;

import com.nexatech.bodogami.dto.LoginRequestDto;

import java.util.List;

/**
 * Contrato das operações de cliente.
 */
public interface ClienteServiceStrategy {

    ClienteResponseDto cadastrar(ClienteRequestDto dto);

    String login(LoginRequestDto dto);

    InicioClienteResponseDto buscarInicio();

    List<JogoPopularClienteResponseDto> buscarJogosPopulares();

    CategoriasClienteResponseDto buscarCategorias();

    List<JogoPopularClienteResponseDto> buscarRecomendacoes();
}
