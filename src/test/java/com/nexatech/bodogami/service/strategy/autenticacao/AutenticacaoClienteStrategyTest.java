package com.nexatech.bodogami.service.strategy.autenticacao;

import com.nexatech.bodogami.config.GerenciadorTokenJwt;
import com.nexatech.bodogami.dto.LoginRequestDto;
import com.nexatech.bodogami.dto.LoginResultadoDto;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.repository.ClienteRepository;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AutenticacaoClienteStrategyTest {

    private static final String EMAIL = "cliente@email.com";
    private static final String SENHA = "senha123";
    private static final String SENHA_CRIPTOGRAFADA = "$2a$10$hash";

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @InjectMocks
    private AutenticacaoClienteStrategy estrategia;

    private LoginRequestDto loginRequest() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail(EMAIL);
        dto.setSenha(SENHA);
        return dto;
    }

    private Cliente cliente() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setNome("Cliente");
        cliente.setEmail(EMAIL);
        cliente.setSenha(SENHA_CRIPTOGRAFADA);
        return cliente;
    }

    @Nested
    @DisplayName("Teste autenticar")
    class AutenticarTest {

        @Test
        @DisplayName("Deve retornar token e dados do cliente quando credenciais forem válidas")
        void deveRetornarTokenQuandoCredenciaisValidas() {
            // Given
            Mockito.when(clienteRepository.findByEmail(EMAIL)).thenReturn(Optional.of(cliente()));
            Mockito.when(passwordEncoder.matches(SENHA, SENHA_CRIPTOGRAFADA)).thenReturn(true);
            Mockito.when(gerenciadorTokenJwt.gerarToken(1, EMAIL, "CLIENTE")).thenReturn("token-jwt");

            // When
            LoginResultadoDto resultado = estrategia.autenticar(loginRequest());

            // Then
            Assertions.assertEquals("token-jwt", resultado.token());
            Assertions.assertEquals(1, resultado.resposta().getId());
            Assertions.assertEquals("CLIENTE", resultado.resposta().getTipo());
        }

        @Test
        @DisplayName("Deve lançar exceção quando senha estiver incorreta")
        void deveLancarExcecaoQuandoSenhaIncorreta() {
            // Given
            Mockito.when(clienteRepository.findByEmail(EMAIL)).thenReturn(Optional.of(cliente()));
            Mockito.when(passwordEncoder.matches(SENHA, SENHA_CRIPTOGRAFADA)).thenReturn(false);

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> estrategia.autenticar(loginRequest())
            );

            Assertions.assertEquals(HttpStatus.UNAUTHORIZED, excecao.getStatusCode());
            Mockito.verifyNoInteractions(gerenciadorTokenJwt);
        }
    }
}
