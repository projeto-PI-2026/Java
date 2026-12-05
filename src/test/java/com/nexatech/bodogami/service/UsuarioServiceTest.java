package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Usuario.UsuarioRequestDto;
import com.nexatech.bodogami.dto.Usuario.UsuarioResponseDto;
import com.nexatech.bodogami.entity.Usuario;
import com.nexatech.bodogami.mapper.UsuarioMapper;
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

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    // Os métodos do UsuarioMapper são estáticos, então a conversão real é executada
    @Mock
    private UsuarioMapper usuarioMapper;

    @InjectMocks
    private UsuarioService usuarioService;

    private UsuarioRequestDto usuarioRequest() {
        UsuarioRequestDto dto = new UsuarioRequestDto();
        dto.setNome("Funcionário");
        dto.setEmail("funcionario@email.com");
        dto.setSenha("senha123");
        dto.setCargo("ATENDENTE");
        dto.setAtivo(true);
        return dto;
    }

    @Nested
    @DisplayName("Teste cadastrar")
    class CadastrarTest {

        @Test
        @DisplayName("Deve cadastrar usuário com sucesso")
        void deveCadastrarUsuarioComSucesso() {
            // Given
            UsuarioRequestDto dto = usuarioRequest();

            Mockito.when(usuarioRepository.existsByEmail(dto.getEmail()))
                    .thenReturn(false);
            Mockito.when(usuarioRepository.save(Mockito.any(Usuario.class)))
                    .thenAnswer(invocacao -> {
                        Usuario usuario = invocacao.getArgument(0);
                        usuario.setId(1);
                        return usuario;
                    });

            // When
            UsuarioResponseDto resultado = usuarioService.cadastrar(dto);

            // Then
            Assertions.assertEquals(1, resultado.getId());
            Assertions.assertEquals("Funcionário", resultado.getNome());
            Assertions.assertEquals("funcionario@email.com", resultado.getEmail());
            Assertions.assertEquals("ATENDENTE", resultado.getCargo());
        }

        @Test
        @DisplayName("Deve lançar exceção quando e-mail já estiver cadastrado")
        void deveLancarExcecaoQuandoEmailJaCadastrado() {
            // Given
            UsuarioRequestDto dto = usuarioRequest();

            Mockito.when(usuarioRepository.existsByEmail(dto.getEmail()))
                    .thenReturn(true);

            // When / Then
            ResponseStatusException excecao = Assertions.assertThrows(
                    ResponseStatusException.class,
                    () -> usuarioService.cadastrar(dto)
            );

            Assertions.assertEquals(HttpStatus.CONFLICT, excecao.getStatusCode());
            Mockito.verify(usuarioRepository, Mockito.never())
                    .save(Mockito.any(Usuario.class));
        }
    }
}
