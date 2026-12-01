package com.nexatech.bodogami.controller;

import com.nexatech.bodogami.dto.Aluguel.AluguelResponseDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.mapper.AluguelMapper;
import com.nexatech.bodogami.service.AcessoService;
import com.nexatech.bodogami.service.AluguelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/alugueis")
@Tag(name = "Aluguéis", description = "Consulta de locações ativas, devolvidas e atrasadas")
public class AluguelController {

    private final AluguelService aluguelService;
    private final AcessoService acessoService;

    public AluguelController(AluguelService aluguelService, AcessoService acessoService) {
        this.aluguelService = aluguelService;
        this.acessoService = acessoService;
    }

    @GetMapping
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Listar aluguéis", description = "Cliente vê os seus; funcionário pode filtrar por cliente e status")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluguéis listados"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<List<AluguelResponseDto>> listar(
            @RequestParam(required = false) Integer clienteId,
            @RequestParam(required = false) StatusAluguel status,
            Authentication authentication) {
        Integer clienteFiltro = acessoService.isUsuario(authentication)
                ? clienteId
                : acessoService.resolverClienteId(clienteId, authentication);

        return ResponseEntity.ok(AluguelMapper.toResponse(
                aluguelService.listar(clienteFiltro, status)
        ));
    }

    @GetMapping("/atrasados")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Listar aluguéis atrasados", description = "Base para inadimplência e alertas. Requer funcionário")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluguéis atrasados listados")
    })
    public ResponseEntity<List<AluguelResponseDto>> atrasados() {
        return ResponseEntity.ok(AluguelMapper.toResponse(aluguelService.atrasados()));
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Buscar aluguel por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aluguel encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Aluguel não encontrado")
    })
    public ResponseEntity<AluguelResponseDto> buscarPorId(
            @PathVariable Integer id,
            Authentication authentication) {
        Aluguel aluguel = aluguelService.buscarPorId(id);
        acessoService.validarAcessoAluguel(aluguel, authentication);
        return ResponseEntity.ok(AluguelMapper.toResponse(aluguel));
    }
}
