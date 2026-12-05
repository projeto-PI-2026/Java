package com.nexatech.bodogami.service;

import com.nexatech.bodogami.config.GerenciadorTokenJwt;
import com.nexatech.bodogami.dto.Cliente.ClienteRequestDto;
import com.nexatech.bodogami.dto.Cliente.ClienteResponseDto;
import com.nexatech.bodogami.dto.LoginRequestDto;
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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    private static final String CPF_FORMATADO = "123.456.789-00";
    private static final String CPF_SEM_FORMATACAO = "12345678900";
    private static final String EMAIL = "cliente@email.com";

    @Mock
    private GerenciadorTokenJwt gerenciadorTokenJwt;

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteService clienteService;

    private ClienteRequestDto clienteRequest() {
        ClienteRequestDto dto = new ClienteRequestDto();
        dto.setNome("Cliente");
        dto.setCpf(CPF_FORMATADO);
        dto.setDataNascimento(LocalDate.now().minusYears(25));
        dto.setEmail(EMAIL);
        dto.setTelefone("11999999999");
        dto.setSenha("senha123");
        dto.setLogradouro("Rua A, 100");
        dto.setBairro("Centro");
        dto.setCidade("São Paulo");
        dto.setAceitouTermo(true);
        return dto;
    }

    private void assertExcecaoSemSalvar(ClienteRequestDto dto, HttpStatus statusEsperado) {
        ResponseStatusException excecao = Assertions.assertThrows(
                ResponseStatusException.class,
                () -> clienteService.cadastrar(dto)
        );

        Assertions.assertEquals(statusEsperado, excecao.getStatusCode());
        Mockito.verify(clienteRepository, Mockito.never()).save(Mockito.any(Cliente.class));
    }

    @Nested
    @DisplayName("Teste cadastrar")
    class CadastrarTest {

        @Test
        @DisplayName("Deve cadastrar cliente com sucesso salvando CPF sem formatação")
        void deveCadastrarClienteComSucesso() {
            // Given
            ClienteRequestDto dto = clienteRequest();

            Mockito.when(clienteRepository.existsByCpf(CPF_SEM_FORMATACAO)).thenReturn(false);
            Mockito.when(clienteRepository.existsByEmail(EMAIL)).thenReturn(false);
            Mockito.when(clienteRepository.save(Mockito.any(Cliente.class)))
                    .thenAnswer(invocacao -> {
                        Cliente cliente = invocacao.getArgument(0);
                        cliente.setId(1);
                        return cliente;
                    });

            // When
            ClienteResponseDto resultado = clienteService.cadastrar(dto);

            // Then
            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals("Cliente", resultado.getNome());
            Assertions.assertEquals(CPF_SEM_FORMATACAO, resultado.getCpf());
            Assertions.assertEquals(EMAIL, resultado.getEmail());
            Assertions.assertNotNull(resultado.getTermoAceitoEm());
        }

        @Test
        @DisplayName("Deve lançar exceção quando data de nascimento for nula")
        void deveLancarExcecaoQuandoDataNascimentoNula() {
            ClienteRequestDto dto = clienteRequest();
            dto.setDataNascimento(null);

            assertExcecaoSemSalvar(dto, HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Deve lançar exceção quando cliente for menor de 18 anos")
        void deveLancarExcecaoQuandoClienteMenorDeIdade() {
            ClienteRequestDto dto = clienteRequest();
            dto.setDataNascimento(LocalDate.now().minusYears(17));

            assertExcecaoSemSalvar(dto, HttpStatus.BAD_REQUEST);
        }

        @Test
        @DisplayName("Deve lançar exceção quando CPF já estiver cadastrado")
        void deveLancarExcecaoQuandoCpfJaCadastrado() {
            ClienteRequestDto dto = clienteRequest();
            Mockito.when(clienteRepository.existsByCpf(CPF_SEM_FORMATACAO)).thenReturn(true);

            assertExcecaoSemSalvar(dto, HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("Deve lançar exceção quando e-mail já estiver cadastrado")
        void deveLancarExcecaoQuandoEmailJaCadastrado() {
            ClienteRequestDto dto = clienteRequest();
            Mockito.when(clienteRepository.existsByCpf(CPF_SEM_FORMATACAO)).thenReturn(false);
            Mockito.when(clienteRepository.existsByEmail(EMAIL)).thenReturn(true);

            assertExcecaoSemSalvar(dto, HttpStatus.CONFLICT);
        }

        @Test
        @DisplayName("Deve lançar exceção quando termo de locação não for aceito")
        void deveLancarExcecaoQuandoTermoNaoAceito() {
            ClienteRequestDto dto = clienteRequest();
            dto.setAceitouTermo(false);
            Mockito.when(clienteRepository.existsByCpf(CPF_SEM_FORMATACAO)).thenReturn(false);
            Mockito.when(clienteRepository.existsByEmail(EMAIL)).thenReturn(false);

            assertExcecaoSemSalvar(dto, HttpStatus.BAD_REQUEST);
        }
    }

    @Nested
    @DisplayName("Teste login")
    class LoginTest {

        private LoginRequestDto loginRequest(String senha) {
            LoginRequestDto dto = new LoginRequestDto();
            dto.setEmail(EMAIL);
            dto.setSenha(senha);
            return dto;
        }

        private Cliente clienteComSenha(String senha) {
            Cliente cliente = new Cliente();
            cliente.setId(1);
            cliente.setEmail(EMAIL);
            cliente.setSenha(new BCryptPasswordEncoder().encode(senha));
            return cliente;
        }

        @Test
        @DisplayName("Deve retornar token quando credenciais forem válidas")
        void deveRetornarTokenQuandoCredenciaisValidas() {
            // Given
            Mockito.when(clienteRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(clienteComSenha("senha123")));
            Mockito.when(gerenciadorTokenJwt.gerarToken(1, EMAIL, "CLIENTE"))
                    .thenReturn("token-jwt");

            // When
            String resultado = clienteService.login(loginRequest("senha123"));

            // Then
            Assertions.assertEquals("token-jwt", resultado);
        }

        @Test
        @DisplayName("Deve lançar exceção quando senha estiver incorreta")
        void deveLancarExcecaoQuandoSenhaIncorreta() {
            // Given
            Mockito.when(clienteRepository.findByEmail(EMAIL))
                    .thenReturn(Optional.of(clienteComSenha("senha123")));

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> clienteService.login(loginRequest("senhaErrada"))
            );

            Assertions.assertEquals(HttpStatus.UNAUTHORIZED, excecao.getStatusCode());
            Mockito.verifyNoInteractions(gerenciadorTokenJwt);
        }
    }
}
