package com.nexatech.bodogami.controller;

import com.nexatech.bodogami.dto.Aluguel.InadimplenciaResponseDto;
import com.nexatech.bodogami.dto.Cliente.*;
import com.nexatech.bodogami.service.AcessoService;
import com.nexatech.bodogami.service.AluguelService;
import com.nexatech.bodogami.service.strategy.ClienteServiceStrategy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Cadastro de clientes da locadora")
public class ClienteController {

    private final ClienteServiceStrategy clienteService;
    private final AluguelService aluguelService;
    private final AcessoService acessoService;

    public ClienteController(
            ClienteServiceStrategy clienteService,
            AluguelService aluguelService,
            AcessoService acessoService
    ) {
        this.clienteService = clienteService;
        this.aluguelService = aluguelService;
        this.acessoService = acessoService;
    }

    @PostMapping
    @Operation(summary = "Cadastrar um cliente", description = "Cria uma conta de cliente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos (CPF, idade ou termo de locação)"),
            @ApiResponse(responseCode = "409", description = "CPF ou e-mail já cadastrado")
    })
    public ResponseEntity<ClienteResponseDto> cadastrar(
            @Valid @RequestBody ClienteRequestDto dto) {

        ClienteResponseDto resposta = clienteService.cadastrar(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @GetMapping("/{id}/inadimplencia")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Consultar inadimplência", description = "Retorna atrasos e bloqueio do cliente. Cliente vê o próprio; funcionário vê qualquer um")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Inadimplência consultada"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public ResponseEntity<InadimplenciaResponseDto> consultarInadimplencia(
            @Parameter(description = "Identificador do cliente", example = "1")
            @PathVariable Integer id,
            Authentication authentication) {
        acessoService.validarAcessoCliente(id, authentication);
        return ResponseEntity.ok(aluguelService.inadimplencia(id));
    }

    @GetMapping("/inicio")
    @Operation(
            summary = "Consultar dados da página inicial",
            description = "Retorna informações gerais para a tela inicial do cliente"
    )
    public ResponseEntity<InicioClienteResponseDto> buscarInicio() {

        return ResponseEntity.ok(clienteService.buscarInicio());
    }

    @GetMapping("/inicio/jogos-populares")
    public ResponseEntity<List<JogoPopularClienteResponseDto>> buscarJogosPopulares() {
        return ResponseEntity.ok(clienteService.buscarJogosPopulares());
    }

    @GetMapping("/inicio/categorias")
    public ResponseEntity<CategoriasClienteResponseDto> buscarCategorias() {
        return ResponseEntity.ok(clienteService.buscarCategorias());
    }

    @GetMapping("/inicio/recomendacoes")
    public ResponseEntity<List<JogoPopularClienteResponseDto>> buscarRecomendacoes() {
        return ResponseEntity.ok(clienteService.buscarRecomendacoes());
    }
}
