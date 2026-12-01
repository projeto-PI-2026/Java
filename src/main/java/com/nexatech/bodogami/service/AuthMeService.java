package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AuthMeResponseDto;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Usuario;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthMeService {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public AuthMeService(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public AuthMeResponseDto buscar(String email, String tipo) {
        if ("CLIENTE".equals(tipo)) {
            Cliente cliente = clienteRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida"));

            return new AuthMeResponseDto(
                    cliente.getId(),
                    cliente.getNome(),
                    cliente.getEmail(),
                    "CLIENTE",
                    null
            );
        }

        if ("USUARIO".equals(tipo)) {
            Usuario usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida"));

            return new AuthMeResponseDto(
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getEmail(),
                    "USUARIO",
                    usuario.getCargo()
            );
        }

        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida");
    }
}
