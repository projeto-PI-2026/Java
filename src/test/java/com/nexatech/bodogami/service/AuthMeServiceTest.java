package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AuthMeResponseDto;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Usuario;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.UsuarioRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AuthMeServiceTest {

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private AuthMeService authMeService;

    @Nested
    @DisplayName("Teste buscar dados do autenticado")
    class BuscarTest {

        @Test
        @DisplayName("Deve retornar dados do cliente autenticado sem cargo")
        void deveRetornarDadosDoClienteAutenticado() {
            // Given
            Cliente cliente = new Cliente();
            cliente.setId(7);
            cliente.setNome("Cliente");
            cliente.setEmail("cliente@email.com");

            Mockito.when(clienteRepository.findByEmail("cliente@email.com"))
                    .thenReturn(Optional.of(cliente));

            // When
            AuthMeResponseDto resultado = authMeService.buscar("cliente@email.com", "CLIENTE");

            // Then
            Assertions.assertEquals(7, resultado.getId());
            Assertions.assertEquals("Cliente", resultado.getNome());
            Assertions.assertEquals("CLIENTE", resultado.getTipo());
            Assertions.assertNull(resultado.getCargo());
        }

        @Test
        @DisplayName("Deve retornar dados do usuário autenticado com cargo")
        void deveRetornarDadosDoUsuarioComCargo() {
            // Given
            Usuario usuario = new Usuario();
            usuario.setId(3);
            usuario.setNome("Funcionário");
            usuario.setEmail("funcionario@email.com");
            usuario.setCargo("ATENDENTE");

            Mockito.when(usuarioRepository.findByEmail("funcionario@email.com"))
                    .thenReturn(Optional.of(usuario));

            // When
            AuthMeResponseDto resultado = authMeService.buscar("funcionario@email.com", "USUARIO");

            // Then
            Assertions.assertEquals(3, resultado.getId());
            Assertions.assertEquals("USUARIO", resultado.getTipo());
            Assertions.assertEquals("ATENDENTE", resultado.getCargo());
        }

        @Test
        @DisplayName("Deve lançar exceção quando tipo for desconhecido")
        void deveLancarExcecaoQuandoTipoDesconhecido() {
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> authMeService.buscar("pessoa@email.com", "OUTRO")
            );

            Assertions.assertEquals(HttpStatus.UNAUTHORIZED, excecao.getStatusCode());
            Mockito.verifyNoInteractions(clienteRepository, usuarioRepository);
        }
    }
}
