package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Aluguel.InadimplenciaResponseDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoItemRequestDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoRequestDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ChecklistRetirada;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Devolucao;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.ItemAluguel;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.AluguelInvalidoException;
import com.nexatech.bodogami.exception.AluguelNaoEncontradoException;
import com.nexatech.bodogami.exception.ClienteNaoEncontradoException;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.exception.PedidoNaoEncontradoException;
import com.nexatech.bodogami.mapper.AluguelMapper;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.DevolucaoRepository;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AluguelService {

    private static final List<String> STATUS_EXEMPLAR_DISPONIVEL = List.of("Disponível");

    private final AluguelRepository aluguelRepository;
    private final PedidoRepository pedidoRepository;
    private final ChecklistRetiradaRepository checklistRepository;
    private final PagamentoRepository pagamentoRepository;
    private final ExemplarRepository exemplarRepository;
    private final ClienteRepository clienteRepository;
    private final DevolucaoRepository devolucaoRepository;

    public AluguelService(
            AluguelRepository aluguelRepository,
            PedidoRepository pedidoRepository,
            ChecklistRetiradaRepository checklistRepository,
            PagamentoRepository pagamentoRepository,
            ExemplarRepository exemplarRepository,
            ClienteRepository clienteRepository,
            DevolucaoRepository devolucaoRepository
    ) {
        this.aluguelRepository = aluguelRepository;
        this.pedidoRepository = pedidoRepository;
        this.checklistRepository = checklistRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.exemplarRepository = exemplarRepository;
        this.clienteRepository = clienteRepository;
        this.devolucaoRepository = devolucaoRepository;
    }

    @Transactional
    public Aluguel iniciarSePronto(Pedido pedido) {
        if (pedido == null || pedido.getId() == null) {
            return null;
        }

        Aluguel existente = aluguelRepository.findByPedidoId(pedido.getId()).orElse(null);
        if (existente != null) {
            return existente;
        }

        if (pedido.getStatus() == StatusPedido.CANCELADO || pedido.getStatus() == StatusPedido.DEVOLVIDO) {
            return null;
        }

        if (!checklistCompleto(pedido) || !pagamentoConfirmado(pedido)) {
            return null;
        }

        Aluguel aluguel = new Aluguel();
        aluguel.setPedido(pedido);
        aluguel.setCliente(pedido.getCliente());
        aluguel.setStatus(StatusAluguel.ATIVO);
        aluguel.setDataRetirada(LocalDate.now());
        aluguel.setDataPrevista(pedido.getDataDevolucao());
        aluguel.setValorTotal(pedido.getValorTotal());

        for (ItemPedido item : pedido.getItens()) {
            List<Exemplar> disponiveis = exemplarRepository.findByJogoIdAndStatusIn(
                    item.getJogo().getId(),
                    STATUS_EXEMPLAR_DISPONIVEL
            );

            if (disponiveis.size() < item.getQuantidade()) {
                throw new ExemplarIndisponivelException(
                        "Não há exemplares disponíveis para o jogo " + item.getJogo().getNome()
                );
            }

            for (int i = 0; i < item.getQuantidade(); i++) {
                Exemplar exemplar = disponiveis.get(i);
                exemplar.setStatus("Alugado");
                exemplarRepository.save(exemplar);

                ItemAluguel itemAluguel = new ItemAluguel();
                itemAluguel.setExemplar(exemplar);
                itemAluguel.setEstadoSaida(exemplar.getEstadoConservacao());
                aluguel.adicionarItem(itemAluguel);
            }
        }

        Aluguel aluguelSalvo = aluguelRepository.save(aluguel);
        pedido.setStatus(StatusPedido.RETIRADO);
        pedidoRepository.save(pedido);

        return aluguelSalvo;
    }

    @Transactional
    public void atualizarAtrasados() {
        LocalDate hoje = LocalDate.now();
        List<Aluguel> ativos = aluguelRepository.findByStatus(StatusAluguel.ATIVO);

        List<Aluguel> vencidos = ativos.stream()
                .filter(aluguel -> aluguel.getDataPrevista() != null
                        && aluguel.getDataPrevista().isBefore(hoje))
                .toList();

        vencidos.forEach(aluguel -> aluguel.setStatus(StatusAluguel.ATRASADO));
        aluguelRepository.saveAll(vencidos);
    }

    public List<Aluguel> listar(Integer clienteId, StatusAluguel status) {
        atualizarAtrasados();

        if (clienteId != null) {
            return status == null
                    ? aluguelRepository.findByClienteId(clienteId)
                    : aluguelRepository.findByClienteIdAndStatus(clienteId, status);
        }

        return status == null
                ? aluguelRepository.findAll()
                : aluguelRepository.findByStatus(status);
    }

    public Aluguel buscarPorId(Integer id) {
        return aluguelRepository.findById(id)
                .orElseThrow(() -> new AluguelNaoEncontradoException("Aluguel não encontrado"));
    }

    public List<Aluguel> atrasados() {
        atualizarAtrasados();
        return aluguelRepository.findByStatus(StatusAluguel.ATRASADO);
    }

    public InadimplenciaResponseDto inadimplencia(Integer clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        atualizarAtrasados();
        List<Aluguel> atrasados = aluguelRepository.findByClienteId(clienteId).stream()
                .filter(this::estaEmAtraso)
                .toList();

        BigDecimal valorPendente = atrasados.stream()
                .map(Aluguel::getValorTotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        InadimplenciaResponseDto response = new InadimplenciaResponseDto();
        response.setClienteId(cliente.getId());
        response.setNome(cliente.getNome());
        response.setBloqueado(!atrasados.isEmpty());
        response.setQuantidadeAtrasos(atrasados.size());
        response.setValorPendente(valorPendente);
        response.setAlugueis(AluguelMapper.toResponse(atrasados));

        return response;
    }

    @Transactional
    public Devolucao registrarDevolucao(Integer pedidoId, DevolucaoRequestDto dto) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new PedidoNaoEncontradoException("Pedido não encontrado"));

        Aluguel aluguel = aluguelRepository.findByPedidoId(pedidoId)
                .orElseThrow(() -> new AluguelInvalidoException("Pedido ainda não possui aluguel ativo"));

        if (aluguel.getStatus() == StatusAluguel.DEVOLVIDO) {
            throw new AluguelInvalidoException("Aluguel já foi devolvido");
        }

        atualizarAtrasados();

        DevolucaoRequestDto request = dto == null ? new DevolucaoRequestDto() : dto;
        Map<Integer, DevolucaoItemRequestDto> porExemplar = request.getItens() == null
                ? Map.of()
                : request.getItens().stream()
                        .filter(item -> item.getExemplarId() != null)
                        .collect(Collectors.toMap(
                                DevolucaoItemRequestDto::getExemplarId,
                                Function.identity(),
                                (primeiro, segundo) -> segundo
                        ));

        boolean avariaGeral = temTexto(request.getAvaria()) || temTexto(request.getPecaFaltante());

        for (ItemAluguel item : aluguel.getItens()) {
            DevolucaoItemRequestDto itemRequest = item.getExemplar() == null
                    ? null
                    : porExemplar.get(item.getExemplar().getId());

            String estadoRetorno = itemRequest != null && temTexto(itemRequest.getEstadoRetorno())
                    ? itemRequest.getEstadoRetorno()
                    : item.getEstadoSaida();
            item.setEstadoRetorno(estadoRetorno);

            boolean temAvaria = avariaGeral
                    || (itemRequest != null && Boolean.TRUE.equals(itemRequest.getAvaria()))
                    || (itemRequest != null && temTexto(itemRequest.getPecaFaltante()));

            Exemplar exemplar = item.getExemplar();
            if (exemplar != null) {
                exemplar.setStatus(temAvaria ? "Manutenção" : "Disponível");
                exemplarRepository.save(exemplar);
            }
        }

        LocalDate hoje = LocalDate.now();
        aluguel.setStatus(StatusAluguel.DEVOLVIDO);
        aluguel.setDataDevolucao(hoje);
        aluguelRepository.save(aluguel);

        pedido.setStatus(StatusPedido.DEVOLVIDO);
        pedidoRepository.save(pedido);

        Devolucao devolucao = new Devolucao();
        devolucao.setAluguel(aluguel);
        devolucao.setData(java.time.LocalDateTime.now());
        devolucao.setAvaria(request.getAvaria());
        devolucao.setPecaFaltante(request.getPecaFaltante());
        devolucao.setObservacao(request.getObservacao());

        return devolucaoRepository.save(devolucao);
    }

    private boolean estaEmAtraso(Aluguel aluguel) {
        return aluguel.getStatus() != StatusAluguel.DEVOLVIDO
                && aluguel.getDataPrevista() != null
                && aluguel.getDataPrevista().isBefore(LocalDate.now());
    }

    private boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }

    private boolean checklistCompleto(Pedido pedido) {
        List<ChecklistRetirada> checklists = checklistRepository.findByPedidoId(pedido.getId());
        if (checklists.isEmpty()) {
            return false;
        }

        Map<Integer, ChecklistRetirada> porItem = checklists.stream()
                .filter(checklist -> checklist.getItemPedido() != null)
                .collect(Collectors.toMap(
                        checklist -> checklist.getItemPedido().getId(),
                        Function.identity(),
                        (primeiro, segundo) -> segundo
                ));

        for (ItemPedido item : pedido.getItens()) {
            ChecklistRetirada checklist = porItem.get(item.getId());
            if (checklist == null || !Boolean.TRUE.equals(checklist.getConferido())) {
                return false;
            }
        }

        return true;
    }

    private boolean pagamentoConfirmado(Pedido pedido) {
        return pagamentoRepository.existsByPedidoIdAndStatus(
                pedido.getId(),
                StatusPagamento.PAGO
        );
    }
}
