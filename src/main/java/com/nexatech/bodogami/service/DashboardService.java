
package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.*;
import com.nexatech.bodogami.entity.enums.StatusAluguel;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final PedidoRepository pedidoRepository;
    private final AluguelRepository aluguelRepository;
    private final ItemAluguelRepository itemAluguelRepository;
    private final ClienteRepository clienteRepository;
    private final ExemplarRepository exemplarRepository;

    public DashboardService(PedidoRepository pedidoRepository, AluguelRepository aluguelRepository, ItemAluguelRepository itemAluguelRepository, ClienteRepository clienteRepository, ExemplarRepository exemplarRepository) {
        this.pedidoRepository = pedidoRepository;
        this.aluguelRepository = aluguelRepository;
        this.itemAluguelRepository = itemAluguelRepository;
        this.clienteRepository = clienteRepository;
        this.exemplarRepository = exemplarRepository;
    }

    public DashboardResumoDto buscarResumo() {

        return new DashboardResumoDto(
                aluguelRepository.somarFaturamento(),
                aluguelRepository.countByStatus(StatusAluguel.ATIVO),
                aluguelRepository.countByStatus(StatusAluguel.ATRASADO),
                aluguelRepository.contarClientesDistintosPorStatus(StatusAluguel.ATRASADO)
        );
    }

    public DashboardFaturamentoDto buscarFaturamento() {

        return new DashboardFaturamentoDto(
                pedidoRepository.somarFaturamentoPorStatus(StatusPedido.PAGO)
        );
    }

    public DashboardAlugueisDto buscarAlugueisAtivos() {

        return new DashboardAlugueisDto(
                aluguelRepository.countByStatus(StatusAluguel.ATIVO)
        );
    }

    public DashboardAtrasosDto buscarAtrasos() {

        return new DashboardAtrasosDto(
                aluguelRepository.countByStatus(StatusAluguel.ATRASADO)
        );
    }

    public DashboardInadimplentesDto buscarInadimplentes() {

        return new DashboardInadimplentesDto(
                aluguelRepository.contarClientesDistintosPorStatus(
                        StatusAluguel.ATRASADO
                )
        );
    }

    public List<DashboardJogoPopularDto> buscarJogosPopulares() {

        return itemAluguelRepository.buscarJogosMaisAlugados(
                (Pageable) PageRequest.of(0, 5)
        );
    }

    public List<DashboardDistribuicaoGeograficaDto> buscarDistribuicaoGeografica() {

        return clienteRepository.buscarDistribuicaoGeografica(
                (Pageable) PageRequest.of(0, 10)
        );
    }

    public List<DashboardProximaRetiradaDto> buscarProximasRetiradas() {

        return pedidoRepository.buscarProximasRetiradas(
                StatusPedido.PRONTO_RETIRADA,
                LocalDate.now(),
                (Pageable) PageRequest.of(0, 10)
        );
    }

    public List<DashboardManutencaoDto> buscarManutencoes() {

        return exemplarRepository.buscarExemplaresEmManutencao();
    }

}
