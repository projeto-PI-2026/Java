package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Jogo.DisponibilidadeResponseDto;
import com.nexatech.bodogami.dto.Pedido.ItemPedidoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PedidoRequestDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.PedidoInvalidoException;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import com.nexatech.bodogami.service.strategy.JogoServiceStrategy;
import com.nexatech.bodogami.service.strategy.aluguel.ContextoCalculoAluguel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private AluguelRepository aluguelRepository;

    @Mock
    private JogoServiceStrategy jogoService;

    @Mock
    private ContextoCalculoAluguel contextoCalculoAluguel;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void criaPedidoComSucesso() {
        Cliente cliente = new Cliente();
        cliente.setId(1);
        cliente.setNome("Cliente");

        Jogo jogo = new Jogo();
        jogo.setId(10);
        jogo.setNome("Catan");
        jogo.setValorAluguelDiaria(10.0);

        PedidoRequestDto dto = pedidoRequestDto(1, jogo.getId());

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(aluguelRepository.findByClienteId(1)).thenReturn(List.of());
        when(jogoService.buscarPorId(10)).thenReturn(jogo);
        when(jogoService.calcularDisponibilidade(any(), any(), any()))
                .thenReturn(new DisponibilidadeResponseDto(
                        jogo.getId(),
                        jogo.getNome(),
                        dto.getDataRetirada(),
                        dto.getDataDevolucao(),
                        2L,
                        0L,
                        2L,
                        true
                ));
        when(contextoCalculoAluguel.calcular(jogo, 3, ModalidadeAluguel.PADRAO))
                .thenReturn(new BigDecimal("30.00"));
        when(pedidoRepository.existsByCodigo(anyString())).thenReturn(false);
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocation -> {
            Pedido pedido = invocation.getArgument(0);
            pedido.setId(7);
            return pedido;
        });

        Pedido resultado = pedidoService.criar(dto, 1);

        assertEquals(7, resultado.getId());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, resultado.getStatus());
        assertEquals(new BigDecimal("30.00"), resultado.getValorTotal());
        assertEquals(1, resultado.getItens().size());
        assertEquals(3, resultado.getDias());

        ArgumentCaptor<Pedido> captor = ArgumentCaptor.forClass(Pedido.class);
        verify(pedidoRepository).save(captor.capture());
        assertEquals("PED-", captor.getValue().getCodigo().substring(0, 4));
    }

    @Test
    void rejeitaClienteInadimplente() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Aluguel aluguel = new Aluguel();
        aluguel.setStatus(StatusAluguel.ATIVO);
        aluguel.setDataPrevista(LocalDate.now().minusDays(1));

        PedidoRequestDto dto = pedidoRequestDto(1, 10);

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(aluguelRepository.findByClienteId(1)).thenReturn(List.of(aluguel));

        assertThrows(PedidoInvalidoException.class, () -> pedidoService.criar(dto, 1));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    @Test
    void rejeitaJogoSemDisponibilidade() {
        Cliente cliente = new Cliente();
        cliente.setId(1);

        Jogo jogo = new Jogo();
        jogo.setId(10);
        jogo.setNome("Catan");
        jogo.setValorAluguelDiaria(10.0);

        PedidoRequestDto dto = pedidoRequestDto(1, 10);

        when(clienteRepository.findById(1)).thenReturn(Optional.of(cliente));
        when(aluguelRepository.findByClienteId(1)).thenReturn(List.of());
        when(jogoService.buscarPorId(10)).thenReturn(jogo);
        when(jogoService.calcularDisponibilidade(any(), any(), any()))
                .thenReturn(new DisponibilidadeResponseDto(
                        jogo.getId(),
                        jogo.getNome(),
                        dto.getDataRetirada(),
                        dto.getDataDevolucao(),
                        1L,
                        1L,
                        0L,
                        false
                ));

        assertThrows(PedidoInvalidoException.class, () -> pedidoService.criar(dto, 1));
        verify(pedidoRepository, never()).save(any(Pedido.class));
    }

    private PedidoRequestDto pedidoRequestDto(Integer clienteId, Integer jogoId) {
        ItemPedidoRequestDto item = new ItemPedidoRequestDto();
        item.setJogoId(jogoId);
        item.setQuantidade(1);

        PedidoRequestDto dto = new PedidoRequestDto();
        dto.setClienteId(clienteId);
        dto.setItens(List.of(item));
        dto.setModalidade(ModalidadePedido.PRESENCIAL);
        dto.setDataRetirada(LocalDate.now().plusDays(1));
        dto.setDataDevolucao(LocalDate.now().plusDays(4));
        dto.setModalidadeAluguel(ModalidadeAluguel.PADRAO);
        return dto;
    }
}
