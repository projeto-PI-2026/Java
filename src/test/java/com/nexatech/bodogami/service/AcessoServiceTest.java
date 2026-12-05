package com.nexatech.bodogami.service;

import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Pedido;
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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class AcessoServiceTest {

    private static final String EMAIL_CLIENTE = "cliente@email.com";

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private AcessoService acessoService;

    private Authentication autenticacaoUsuario() {
        return new UsernamePasswordAuthenticationToken(
                "funcionario@email.com",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USUARIO"))
        );
    }

    private Authentication autenticacaoCliente() {
        return new UsernamePasswordAuthenticationToken(
                EMAIL_CLIENTE,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_CLIENTE"))
        );
    }

    private Cliente clienteComId(Integer id) {
        Cliente cliente = new Cliente();
        cliente.setId(id);
        cliente.setEmail(EMAIL_CLIENTE);
        return cliente;
    }

    private void mockarClienteAutenticado(Integer id) {
        Mockito.when(clienteRepository.findByEmail(EMAIL_CLIENTE))
                .thenReturn(Optional.of(clienteComId(id)));
    }

    @Nested
    @DisplayName("Teste buscar cliente autenticado")
    class ClienteAutenticadoTest {

        @Test
        @DisplayName("Deve retornar cliente autenticado com sucesso")
        void deveRetornarClienteAutenticadoComSucesso() {
            // Given
            mockarClienteAutenticado(1);

            // When
            Cliente resultado = acessoService.clienteAutenticado(autenticacaoCliente());

            // Then
            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals(EMAIL_CLIENTE, resultado.getEmail());
        }

        @Test
        @DisplayName("Deve lançar exceção quando autenticação for nula")
        void deveLancarExcecaoQuandoAutenticacaoNula() {
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> acessoService.clienteAutenticado(null)
            );

            Assertions.assertEquals(HttpStatus.FORBIDDEN, excecao.getStatusCode());
            Mockito.verifyNoInteractions(clienteRepository);
        }
    }

    @Nested
    @DisplayName("Teste resolver id do cliente")
    class ResolverClienteIdTest {

        @Test
        @DisplayName("Deve retornar id informado quando autenticado for usuário")
        void deveRetornarIdInformadoQuandoAutenticadoForUsuario() {
            Integer resultado = acessoService.resolverClienteId(5, autenticacaoUsuario());

            Assertions.assertEquals(5, resultado);
            Mockito.verifyNoInteractions(clienteRepository);
        }

        @Test
        @DisplayName("Deve lançar exceção quando usuário não informar o id do cliente")
        void deveLancarExcecaoQuandoUsuarioNaoInformarClienteId() {
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> acessoService.resolverClienteId(null, autenticacaoUsuario())
            );

            Assertions.assertEquals(HttpStatus.BAD_REQUEST, excecao.getStatusCode());
        }

        @Test
        @DisplayName("Deve lançar exceção quando cliente informar id de outro cliente")
        void deveLancarExcecaoQuandoClienteInformarIdDeOutroCliente() {
            // Given
            mockarClienteAutenticado(1);

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> acessoService.resolverClienteId(2, autenticacaoCliente())
            );

            Assertions.assertEquals(HttpStatus.FORBIDDEN, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validar acesso ao pedido")
    class ValidarAcessoPedidoTest {

        @Test
        @DisplayName("Deve permitir acesso quando pedido pertencer ao cliente autenticado")
        void devePermitirAcessoQuandoPedidoPertencerAoCliente() {
            // Given
            mockarClienteAutenticado(1);
            Pedido pedido = new Pedido();
            pedido.setCliente(clienteComId(1));

            // When / Then
            Assertions.assertDoesNotThrow(
                    () -> acessoService.validarAcessoPedido(pedido, autenticacaoCliente())
            );
        }

        @Test
        @DisplayName("Deve negar acesso quando pedido pertencer a outro cliente")
        void deveNegarAcessoQuandoPedidoPertencerAOutroCliente() {
            // Given
            mockarClienteAutenticado(1);
            Pedido pedido = new Pedido();
            pedido.setCliente(clienteComId(2));

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> acessoService.validarAcessoPedido(pedido, autenticacaoCliente())
            );

            Assertions.assertEquals(HttpStatus.FORBIDDEN, excecao.getStatusCode());
        }
    }

    @Nested
    @DisplayName("Teste validar acesso ao aluguel")
    class ValidarAcessoAluguelTest {

        @Test
        @DisplayName("Deve negar acesso quando aluguel pertencer a outro cliente")
        void deveNegarAcessoQuandoAluguelPertencerAOutroCliente() {
            // Given
            mockarClienteAutenticado(1);
            Aluguel aluguel = new Aluguel();
            aluguel.setCliente(clienteComId(2));

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> acessoService.validarAcessoAluguel(aluguel, autenticacaoCliente())
            );

            Assertions.assertEquals(HttpStatus.FORBIDDEN, excecao.getStatusCode());
        }

        @Test
        @DisplayName("Deve permitir acesso quando autenticado for usuário")
        void devePermitirAcessoQuandoAutenticadoForUsuario() {
            Assertions.assertDoesNotThrow(
                    () -> acessoService.validarAcessoAluguel(new Aluguel(), autenticacaoUsuario())
            );

            Mockito.verifyNoInteractions(clienteRepository);
        }
    }
}
