package com.nexatech.bodogami.controller;

import com.nexatech.bodogami.dto.Pedido.PedidoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PedidoResponseDto;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.mapper.PedidoMapper;
import com.nexatech.bodogami.service.AcessoService;
import com.nexatech.bodogami.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "Checkout e acompanhamento de pedidos de aluguel")
public class PedidoController {

    private final PedidoService pedidoService;
    private final AcessoService acessoService;

    public PedidoController(PedidoService pedidoService, AcessoService acessoService) {
        this.pedidoService = pedidoService;
        this.acessoService = acessoService;
    }

    @PostMapping
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Criar pedido", description = "Cria um pedido de aluguel e valida disponibilidade e inadimplência")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido criado"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou cliente inadimplente"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Cliente ou jogo não encontrado")
    })
    public ResponseEntity<PedidoResponseDto> criar(
            @Valid @RequestBody PedidoRequestDto request,
            Authentication authentication) {
        Integer clienteId = acessoService.resolverClienteId(request.getClienteId(), authentication);
        Pedido pedido = pedidoService.criar(request, clienteId);

        return ResponseEntity.created(URI.create("/pedidos/" + pedido.getId()))
                .body(PedidoMapper.toResponse(pedido));
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Buscar pedido por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado ao pedido"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    public ResponseEntity<PedidoResponseDto> buscarPorId(
            @Parameter(description = "Identificador do pedido", example = "1")
            @PathVariable Integer id,
            Authentication authentication) {
        Pedido pedido = pedidoService.buscarPorId(id);
        acessoService.validarAcessoPedido(pedido, authentication);
        return ResponseEntity.ok(PedidoMapper.toResponse(pedido));
    }

    @GetMapping("/codigo/{codigo}")
    @SecurityRequirement(name = "Bearer")
    @Operation(summary = "Buscar pedido pelo código", description = "Busca usada pelo atendente para retirada e devolução")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado"),
            @ApiResponse(responseCode = "404", description = "Pedido não encontrado")
    })
    public ResponseEntity<PedidoResponseDto> buscarPorCodigo(
            @Parameter(description = "Código do pedido", example = "PED-AB12CD34")
            @PathVariable String codigo) {
        return ResponseEntity.ok(PedidoMapper.toResponse(pedidoService.buscarPorCodigo(codigo)));
    }
}
