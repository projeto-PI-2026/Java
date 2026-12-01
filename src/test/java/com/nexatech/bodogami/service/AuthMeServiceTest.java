package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AuthMeResponseDto;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Usuario;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthMeServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuthMeService authMeService;

    @Test
    void retornaClienteAutenticado() {
        Cliente cliente = new Cliente();
        cliente.setId(7);
        cliente.setNome("Cliente");
        cliente.setEmail("cliente@example.com");

        when(clienteRepository.findByEmail("cliente@example.com")).thenReturn(Optional.of(cliente));

        AuthMeResponseDto resposta = authMeService.buscar("cliente@example.com", "CLIENTE");

        assertEquals(7, resposta.getId());
        assertEquals("Cliente", resposta.getNome());
        assertEquals("CLIENTE", resposta.getTipo());
        assertNull(resposta.getCargo());
    }

    @Test
    void retornaUsuarioAutenticadoComCargo() {
        Usuario usuario = new Usuario();
        usuario.setId(3);
        usuario.setNome("Funcionário");
        usuario.setEmail("funcionario@example.com");
        usuario.setCargo("ATENDENTE");

        when(usuarioRepository.findByEmail("funcionario@example.com")).thenReturn(Optional.of(usuario));

        AuthMeResponseDto resposta = authMeService.buscar("funcionario@example.com", "USUARIO");

        assertEquals(3, resposta.getId());
        assertEquals("USUARIO", resposta.getTipo());
        assertEquals("ATENDENTE", resposta.getCargo());
    }

    @Test
    void rejeitaTipoDesconhecido() {
        assertThrows(ResponseStatusException.class, () -> authMeService.buscar("x@example.com", "OUTRO"));
    }
}
