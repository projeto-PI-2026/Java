package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Pedido.ChecklistItemRequestDto;
import com.nexatech.bodogami.dto.Pedido.ChecklistRequestDto;
import com.nexatech.bodogami.dto.Pedido.DevolucaoRequestDto;
import com.nexatech.bodogami.dto.Pedido.ItemPedidoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PagamentoRequestDto;
import com.nexatech.bodogami.dto.Pedido.PedidoRequestDto;
import com.nexatech.bodogami.entity.Aluguel;
import com.nexatech.bodogami.entity.ChecklistRetirada;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.entity.Devolucao;
import com.nexatech.bodogami.entity.ItemPedido;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.Pagamento;
import com.nexatech.bodogami.entity.Pedido;
import com.nexatech.bodogami.entity.enums.FormaPagamento;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.ModalidadePedido;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPagamento;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.ChecklistNaoEncontradoException;
import com.nexatech.bodogami.exception.ClienteNaoEncontradoException;
import com.nexatech.bodogami.exception.PagamentoInvalidoException;
import com.nexatech.bodogami.exception.PedidoInvalidoException;
import com.nexatech.bodogami.exception.PedidoNaoEncontradoException;
import com.nexatech.bodogami.mapper.PedidoMapper;
import com.nexatech.bodogami.repository.AluguelRepository;
import com.nexatech.bodogami.repository.ChecklistRetiradaRepository;
import com.nexatech.bodogami.repository.ClienteRepository;
import com.nexatech.bodogami.repository.PagamentoRepository;
import com.nexatech.bodogami.repository.PedidoRepository;
import com.nexatech.bodogami.service.strategy.JogoServiceStrategy;
import com.nexatech.bodogami.service.strategy.aluguel.ContextoCalculoAluguel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final AluguelRepository aluguelRepository;
    private final ChecklistRetiradaRepository checklistRepository;
    private final PagamentoRepository pagamentoRepository;
    private final JogoServiceStrategy jogoService;
    private final ContextoCalculoAluguel contextoCalculoAluguel;
    private final AluguelService aluguelService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            AluguelRepository aluguelRepository,
            ChecklistRetiradaRepository checklistRepository,
            PagamentoRepository pagamentoRepository,
            JogoServiceStrategy jogoService,
            ContextoCalculoAluguel contextoCalculoAluguel,
            AluguelService aluguelService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.aluguelRepository = aluguelRepository;
        this.checklistRepository = checklistRepository;
        this.pagamentoRepository = pagamentoRepository;
        this.jogoService = jogoService;
        this.contextoCalculoAluguel = contextoCalculoAluguel;
        this.aluguelService = aluguelService;
    }

    @Transactional
    public Pedido criar(PedidoRequestDto dto, Integer clienteId) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente não encontrado"));

        validarDatas(dto);
        validarEndereco(dto);
        validarInadimplencia(clienteId);

        int dias = (int) ChronoUnit.DAYS.between(dto.getDataRetirada(), dto.getDataDevolucao());
        ModalidadeAluguel modalidadeAluguel = dto.getModalidadeAluguel() == null
                ? ModalidadeAluguel.PADRAO
                : dto.getModalidadeAluguel();

        Map<Integer, Integer> quantidades = agruparItens(dto.getItens());

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setCodigo(gerarCodigo());
        pedido.setModalidade(dto.getModalidade());
        pedido.setModalidadeAluguel(modalidadeAluguel);
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setDataHora(LocalDateTime.now());
        pedido.setDataRetirada(dto.getDataRetirada());
        pedido.setDataDevolucao(dto.getDataDevolucao());
        pedido.setDias(dias);
        pedido.setEndereco(PedidoMapper.toEntity(dto.getEndereco()));

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (Map.Entry<Integer, Integer> entrada : quantidades.entrySet()) {
            Jogo jogo = jogoService.buscarPorId(entrada.getKey());
            int quantidade = entrada.getValue();

            long disponivel = jogoService
                    .calcularDisponibilidade(jogo.getId(), dto.getDataRetirada(), dto.getDataDevolucao())
                    .getQuantidadeDisponivel();

            if (disponivel < quantidade) {
                throw new PedidoInvalidoException(
                        "O jogo " + jogo.getNome() + " não possui disponibilidade suficiente"
                );
            }

            BigDecimal valorUnitario = contextoCalculoAluguel.calcular(jogo, dias, modalidadeAluguel);
            BigDecimal subtotal = valorUnitario
                    .multiply(BigDecimal.valueOf(quantidade))
                    .setScale(2, RoundingMode.HALF_UP);

            ItemPedido item = new ItemPedido();
            item.setJogo(jogo);
            item.setQuantidade(quantidade);
            item.setValorDiaria(BigDecimal.valueOf(jogo.getValorAluguelDiaria()));
            item.setDias(dias);
            item.setSubtotal(subtotal);
            pedido.adicionarItem(item);

            valorTotal = valorTotal.add(subtotal);
        }

        pedido.setValorTotal(valorTotal.setScale(2, RoundingMode.HALF_UP));

        return pedidoRepository.save(pedido);
    }

    public Pedido buscarPorId(Integer id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new PedidoNaoEncontradoException("Pedido não encontrado"));
    }

    public Pedido buscarPorCodigo(String codigo) {
        return pedidoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new PedidoNaoEncontradoException("Pedido não encontrado"));
    }

    @Transactional
    public List<ChecklistRetirada> salvarChecklist(Integer pedidoId, ChecklistRequestDto dto) {
        Pedido pedido = buscarPorId(pedidoId);
        validarPedidoEditavel(pedido);

        Map<Integer, ItemPedido> itensPorId = pedido.getItens().stream()
                .collect(Collectors.toMap(ItemPedido::getId, Function.identity()));

        List<ChecklistRetirada> existentes = checklistRepository.findByPedidoId(pedidoId);
        if (!existentes.isEmpty()) {
            checklistRepository.deleteAll(existentes);
        }

        List<ChecklistRetirada> checklists = new ArrayList<>();
        Set<Integer> itensInformados = new HashSet<>();

        for (ChecklistItemRequestDto itemRequest : dto.getItens()) {
            ItemPedido item = itensPorId.get(itemRequest.getItemPedidoId());
            if (item == null) {
                throw new PedidoInvalidoException("Item do checklist não pertence ao pedido");
            }
            if (!itensInformados.add(item.getId())) {
                throw new PedidoInvalidoException("Item repetido no checklist");
            }

            ChecklistRetirada checklist = new ChecklistRetirada();
            checklist.setPedido(pedido);
            checklist.setItemPedido(item);
            checklist.setConferido(itemRequest.getConferido());
            checklist.setObservacao(itemRequest.getObservacao());
            checklists.add(checklist);
        }

        checklistRepository.saveAll(checklists);
        aluguelService.iniciarSePronto(pedido);

        return checklistRepository.findByPedidoId(pedidoId);
    }

    public List<ChecklistRetirada> buscarChecklist(Integer pedidoId) {
        buscarPorId(pedidoId);

        List<ChecklistRetirada> checklists = checklistRepository.findByPedidoId(pedidoId);
        if (checklists.isEmpty()) {
            throw new ChecklistNaoEncontradoException("Checklist não encontrado");
        }

        return checklists;
    }

    @Transactional
    public Pagamento registrarPagamento(Integer pedidoId, PagamentoRequestDto dto) {
        Pedido pedido = buscarPorId(pedidoId);
        validarPedidoEditavel(pedido);

        if (dto.getForma() == null) {
            throw new PedidoInvalidoException("Informe a forma de pagamento");
        }
        if (pagamentoRepository.existsByPedidoIdAndStatus(pedidoId, StatusPagamento.PAGO)) {
            throw new PagamentoInvalidoException("Pedido já possui pagamento confirmado");
        }

        BigDecimal valor = dto.getValor() == null ? pedido.getValorTotal() : dto.getValor();
        if (valor.compareTo(pedido.getValorTotal()) != 0) {
            throw new PedidoInvalidoException("O pagamento deve ser integral");
        }

        Pagamento pagamento = new Pagamento();
        pagamento.setPedido(pedido);
        pagamento.setForma(dto.getForma());
        pagamento.setStatus(StatusPagamento.PAGO);
        pagamento.setValor(valor);
        pagamento.setData(LocalDateTime.now());
        pagamento = pagamentoRepository.save(pagamento);

        if (pedido.getStatus() != StatusPedido.RETIRADO) {
            pedido.setStatus(StatusPedido.PAGO);
            pedidoRepository.save(pedido);
        }

        Aluguel aluguel = aluguelService.iniciarSePronto(pedido);
        if (aluguel != null) {
            pagamento.setAluguel(aluguel);
            pagamento = pagamentoRepository.save(pagamento);
        }

        return pagamento;
    }

    public Devolucao registrarDevolucao(Integer pedidoId, DevolucaoRequestDto dto) {
        return aluguelService.registrarDevolucao(pedidoId, dto);
    }

    private void validarPedidoEditavel(Pedido pedido) {
        if (pedido.getStatus() == StatusPedido.CANCELADO || pedido.getStatus() == StatusPedido.DEVOLVIDO) {
            throw new PedidoInvalidoException("Pedido não pode ser alterado no status atual");
        }
    }

    private void validarDatas(PedidoRequestDto dto) {        if (dto.getDataRetirada() == null || dto.getDataDevolucao() == null) {
            throw new PedidoInvalidoException("Informe as datas de retirada e devolução");
        }
        if (dto.getDataRetirada().isBefore(LocalDate.now())) {
            throw new PedidoInvalidoException("A data de retirada não pode estar no passado");
        }
        if (!dto.getDataDevolucao().isAfter(dto.getDataRetirada())) {
            throw new PedidoInvalidoException("A data de devolução deve ser posterior à retirada");
        }
    }

    private void validarEndereco(PedidoRequestDto dto) {
        if (dto.getModalidade() == null) {
            throw new PedidoInvalidoException("Informe a modalidade do pedido");
        }
        if (dto.getModalidade() == ModalidadePedido.MOTOBOY && dto.getEndereco() == null) {
            throw new PedidoInvalidoException("Informe o endereço para entrega por motoboy");
        }
    }

    private void validarInadimplencia(Integer clienteId) {
        LocalDate hoje = LocalDate.now();
        boolean inadimplente = aluguelRepository.findByClienteId(clienteId).stream()
                .anyMatch(aluguel -> aluguel.getStatus() != StatusAluguel.DEVOLVIDO
                        && aluguel.getDataPrevista() != null
                        && aluguel.getDataPrevista().isBefore(hoje));

        if (inadimplente) {
            throw new PedidoInvalidoException("Cliente possui aluguel em atraso");
        }
    }

    private Map<Integer, Integer> agruparItens(List<ItemPedidoRequestDto> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new PedidoInvalidoException("Informe ao menos um item");
        }

        Map<Integer, Integer> quantidades = new LinkedHashMap<>();
        for (ItemPedidoRequestDto item : itens) {
            if (item.getJogoId() == null || item.getQuantidade() == null || item.getQuantidade() <= 0) {
                throw new PedidoInvalidoException("Item de pedido inválido");
            }

            quantidades.merge(item.getJogoId(), item.getQuantidade(), Integer::sum);
        }

        return quantidades;
    }

    private String gerarCodigo() {
        String codigo;
        do {
            codigo = "PED-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);
        } while (pedidoRepository.existsByCodigo(codigo));

        return codigo;
    }
}
