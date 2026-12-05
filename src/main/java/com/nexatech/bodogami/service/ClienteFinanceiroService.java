package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.AlugueisClienteResponseDto;
import com.nexatech.bodogami.dto.HistoricoEventoDto;
import com.nexatech.bodogami.dto.InadimplenteResponseDto;
import com.nexatech.bodogami.dto.PendenciasResponseDto;
import com.nexatech.bodogami.dto.QuitacaoRequestDto;
import com.nexatech.bodogami.dto.QuitacaoResponseDto;
import com.nexatech.bodogami.exception.NegocioException;
import com.nexatech.bodogami.mapper.ClienteFinanceiroMapper;
import com.nexatech.bodogami.model.Aluguel;
import com.nexatech.bodogami.model.Multa;
import com.nexatech.bodogami.repository.ClienteFinanceiroRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ClienteFinanceiroService {

    public static final String SITUACAO_INADIMPLENTE = "INADIMPLENTE";
    public static final String SITUACAO_EM_DIA = "EM_DIA";
    public static final String STATUS_MULTA_PENDENTE = "PENDENTE";
    public static final String TIPO_PAGAMENTO_MULTA = "MULTA";

    private final ClienteFinanceiroRepository repository;

    public ClienteFinanceiroService(ClienteFinanceiroRepository repository) {
        this.repository = repository;
    }

    public PendenciasResponseDto consultarPendencias(Integer idCliente) {
        String nome = validarCliente(idCliente);

        LocalDate hoje = LocalDate.now();
        List<Multa> multas = repository.listarMultasPendentes(idCliente);

        PendenciasResponseDto resposta = new PendenciasResponseDto();
        resposta.setIdCliente(idCliente);
        resposta.setNomeCliente(nome);
        resposta.setSituacaoFinanceira(definirSituacao(multas, hoje));
        resposta.setQuantidadePendencias(multas.size());
        resposta.setValorTotalEmAberto(somarValor(multas));
        resposta.setPendencias(ClienteFinanceiroMapper.toPendenciaDto(multas, hoje));
        return resposta;
    }

    public AlugueisClienteResponseDto listarAlugueis(Integer idCliente) {
        validarCliente(idCliente);

        List<Aluguel> alugueis = repository.listarAlugueis(idCliente);

        int totalJogos = 0;
        for (Aluguel aluguel : alugueis) {
            totalJogos += aluguel.getQuantidadeJogos();
        }

        AlugueisClienteResponseDto resposta = new AlugueisClienteResponseDto();
        resposta.setIdCliente(idCliente);
        resposta.setQuantidadeAlugueis(alugueis.size());
        resposta.setQuantidadeJogos(totalJogos);
        resposta.setAlugueis(ClienteFinanceiroMapper.toAluguelDto(alugueis));
        return resposta;
    }

    public List<InadimplenteResponseDto> listarInadimplentes() {
        List<InadimplenteResponseDto> inadimplentes = repository.listarInadimplentes(LocalDate.now());
        for (InadimplenteResponseDto inadimplente : inadimplentes) {
            inadimplente.setSituacaoFinanceira(SITUACAO_INADIMPLENTE);
        }
        return inadimplentes;
    }

    public List<HistoricoEventoDto> consultarHistorico(Integer idCliente) {
        validarCliente(idCliente);
        return repository.listarHistorico(idCliente);
    }

    
    public boolean clienteInadimplente(Integer idCliente) {
        validarCliente(idCliente);
        List<Multa> multas = repository.listarMultasPendentes(idCliente);
        return SITUACAO_INADIMPLENTE.equals(definirSituacao(multas, LocalDate.now()));
    }

    @Transactional
    public QuitacaoResponseDto quitarPendencia(Integer idCliente, QuitacaoRequestDto dto) {
        validarCliente(idCliente);

        if (!repository.usuarioAtivo(dto.getIdUsuario())) {
            throw new NegocioException(400, "Usuário responsável inexistente ou inativo");
        }

        validarIdsSemDuplicidade(dto.getIdsMultas());

        List<Multa> multas = repository.buscarMultasPorIds(dto.getIdsMultas());
        validarMultas(idCliente, dto.getIdsMultas(), multas);

        BigDecimal totalDevido = somarValor(multas);
        if (dto.getValor().compareTo(totalDevido) != 0) {
            throw new NegocioException(400,
                    "O valor recebido deve ser igual ao total das multas selecionadas: " + totalDevido);
        }

        LocalDateTime agora = LocalDateTime.now();
        Integer idPagamento;
        try {
            idPagamento = repository.inserirPagamento(idCliente, dto.getIdUsuario(), dto.getNumeroComprovante(),
                    TIPO_PAGAMENTO_MULTA, dto.getValor(), dto.getFormaPagamento(), agora);
        } catch (DuplicateKeyException e) {
            throw new NegocioException(409, "O número de comprovante informado já foi utilizado");
        }

        for (Multa multa : multas) {
            int linhas = repository.quitarMulta(multa.getId(), idPagamento);
            if (linhas != 1) {
                throw new NegocioException(409,
                        "A multa " + multa.getId() + " foi quitada por outra operação. Tente novamente.");
            }
        }

        List<Multa> restantes = repository.listarMultasPendentes(idCliente);

        QuitacaoResponseDto resposta = new QuitacaoResponseDto();
        resposta.setIdPagamento(idPagamento);
        resposta.setIdCliente(idCliente);
        resposta.setNumeroComprovante(dto.getNumeroComprovante());
        resposta.setFormaPagamento(dto.getFormaPagamento());
        resposta.setValorPago(dto.getValor());
        resposta.setDataPagamento(agora);
        resposta.setMultasQuitadas(multas.size());
        resposta.setPendenciasRestantes(restantes.size());
        resposta.setValorEmAbertoRestante(somarValor(restantes));
        resposta.setSituacaoFinanceira(definirSituacao(restantes, LocalDate.now()));
        return resposta;
    }

    private String validarCliente(Integer idCliente) {
        if (idCliente == null || idCliente <= 0) {
            throw new NegocioException(400, "Identificador de cliente inválido");
        }
        String nome = repository.buscarNomeCliente(idCliente);
        if (nome == null) {
            throw new NegocioException(404, "Cliente não encontrado");
        }
        return nome;
    }

    private void validarIdsSemDuplicidade(List<Integer> ids) {
        Set<Integer> vistos = new HashSet<>();
        for (Integer id : ids) {
            if (id == null || !vistos.add(id)) {
                throw new NegocioException(400, "A lista de multas contém valores nulos ou repetidos");
            }
        }
    }

    private void validarMultas(Integer idCliente, List<Integer> ids, List<Multa> multas) {
        if (multas.size() != ids.size()) {
            throw new NegocioException(404, "Multa não encontrada para este cliente");
        }
        for (Multa multa : multas) {
            if (!idCliente.equals(multa.getIdCliente())) {
                throw new NegocioException(404, "Multa não encontrada para este cliente");
            }
            if (!STATUS_MULTA_PENDENTE.equals(multa.getStatus())) {
                throw new NegocioException(409, "A multa " + multa.getId() + " já está paga");
            }
        }
    }

    private BigDecimal somarValor(List<Multa> multas) {
        BigDecimal total = BigDecimal.ZERO;
        for (Multa multa : multas) {
            total = total.add(multa.getValor());
        }
        return total;
    }

    private String definirSituacao(List<Multa> multasPendentes, LocalDate hoje) {
        for (Multa multa : multasPendentes) {
            if (multa.estaVencida(hoje)) {
                return SITUACAO_INADIMPLENTE;
            }
        }
        return SITUACAO_EM_DIA;
    }
}