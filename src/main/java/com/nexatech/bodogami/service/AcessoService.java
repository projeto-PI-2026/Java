package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.repository.ClienteRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AcessoService {

    private final ClienteRepository clienteRepository;

    public AcessoService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public boolean isUsuario(Authentication authentication) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(autoridade -> "ROLE_USUARIO".equals(autoridade.getAuthority()));
    }

    public Integer resolverClienteId(Integer clienteId, Authentication authentication) {
        if (isUsuario(authentication)) {
            if (clienteId == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o clienteId");
            }
            return clienteId;
        }

        Cliente cliente = clienteAutenticado(authentication);
        if (clienteId != null && !clienteId.equals(cliente.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado ao cliente");
        }

        return cliente.getId();
    }

    public Integer clienteIdDoAutenticado(Authentication authentication) {
        if (isUsuario(authentication)) {
            return null;
        }
        return clienteAutenticado(authentication).getId();
    }

    public Cliente clienteAutenticado(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Sessão inválida");
        }

        return clienteRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Cliente autenticado não encontrado"
                ));
    }

    public void validarAcessoPedido(Pedido pedido, Authentication authentication) {
        if (isUsuario(authentication)) {
            return;
        }

        Cliente cliente = clienteAutenticado(authentication);
        if (pedido.getCliente() == null || !cliente.getId().equals(pedido.getCliente().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado ao pedido");
        }
    }

    public void validarAcessoAluguel(Aluguel aluguel, Authentication authentication) {
        if (isUsuario(authentication)) {
            return;
        }

        Cliente cliente = clienteAutenticado(authentication);
        if (aluguel.getCliente() == null || !cliente.getId().equals(aluguel.getCliente().getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado ao aluguel");
        }
    }

    public void validarAcessoCliente(Integer clienteId, Authentication authentication) {
        if (isUsuario(authentication)) {
            return;
        }

        Cliente cliente = clienteAutenticado(authentication);
        if (!cliente.getId().equals(clienteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado ao cliente");
        }
    }
}
