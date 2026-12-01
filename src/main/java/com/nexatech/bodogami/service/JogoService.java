package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Jogo.DisponibilidadeResponseDto;
import com.nexatech.bodogami.dto.Jogo.OrcamentoResponseDto;
import com.nexatech.bodogami.entity.Exemplar;
import com.nexatech.bodogami.entity.Genero;
import com.nexatech.bodogami.entity.Jogo;
import com.nexatech.bodogami.entity.TipoJogo;
import com.nexatech.bodogami.entity.enums.ModalidadeAluguel;
import com.nexatech.bodogami.entity.enums.StatusPedido;
import com.nexatech.bodogami.exception.ExemplarIndisponivelException;
import com.nexatech.bodogami.exception.ExemplarNaoEncontradoException;
import com.nexatech.bodogami.exception.JogoInvalidoException;
import com.nexatech.bodogami.exception.JogoNaoEncontradoException;
import com.nexatech.bodogami.repository.ExemplarRepository;
import com.nexatech.bodogami.repository.GeneroRepository;
import com.nexatech.bodogami.repository.ItemPedidoRepository;
import com.nexatech.bodogami.repository.JogoRepository;
import com.nexatech.bodogami.repository.TipoJogoRepository;
import com.nexatech.bodogami.service.strategy.JogoServiceStrategy;
import com.nexatech.bodogami.service.strategy.aluguel.ContextoCalculoAluguel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class JogoService implements JogoServiceStrategy {

    private static final List<String> STATUS_EXEMPLARES_CONTABILIZADOS =
            List.of("Disponível", "Alugado");

    private static final List<StatusPedido> STATUS_PEDIDOS_RESERVADOS =
            List.of(
                    StatusPedido.AGUARDANDO_PAGAMENTO,
                    StatusPedido.PAGO,
                    StatusPedido.SEPARACAO,
                    StatusPedido.PRONTO_RETIRADA,
                    StatusPedido.RETIRADO
            );

    private final JogoRepository jogoRepository;
    private final TipoJogoRepository tipoJogoRepository;
    private final GeneroRepository generoRepository;
    private final ExemplarRepository exemplarRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final ContextoCalculoAluguel contextoCalculoAluguel;

    public JogoService(
            JogoRepository jogoRepository,
            TipoJogoRepository tipoJogoRepository,
            GeneroRepository generoRepository,
            ExemplarRepository exemplarRepository,
            ItemPedidoRepository itemPedidoRepository,
            ContextoCalculoAluguel contextoCalculoAluguel
    ) {
        this.jogoRepository = jogoRepository;
        this.tipoJogoRepository = tipoJogoRepository;
        this.generoRepository = generoRepository;
        this.exemplarRepository = exemplarRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.contextoCalculoAluguel = contextoCalculoAluguel;
    }

    public List<Jogo> listar() {
        List<Jogo> jogos = jogoRepository.findAll();
        preencherQuantidade(jogos);
        return jogos;
    }

    public List<Jogo> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new JogoInvalidoException("Informe o nome do jogo para a busca");
        }

        List<Jogo> jogos = jogoRepository.findByNomeContainingIgnoreCase(nome);
        preencherQuantidade(jogos);
        return jogos;
    }

    public Jogo buscarPorId(Integer id) {
        Jogo jogo = jogoRepository.findById(id).orElse(null);
        if (jogo == null) {
            throw new JogoNaoEncontradoException("Jogo não encontrado");
        }

        jogo.setQuantidade((int) exemplarRepository.countByJogoId(id));
        return jogo;
    }

    public DisponibilidadeResponseDto calcularDisponibilidade(
            Integer idJogo,
            LocalDate inicio,
            LocalDate fim
    ) {
        if (inicio == null || fim == null || fim.isBefore(inicio)) {
            throw new JogoInvalidoException("Informe um período válido de disponibilidade");
        }

        Jogo jogo = buscarPorId(idJogo);

        long quantidadeTotal = exemplarRepository.countByJogoIdAndStatusIn(
                idJogo,
                STATUS_EXEMPLARES_CONTABILIZADOS
        );

        long quantidadeReservada = itemPedidoRepository.somarQuantidadeReservada(
                idJogo,
                STATUS_PEDIDOS_RESERVADOS,
                inicio,
                fim
        );

        long quantidadeDisponivel = Math.max(0, quantidadeTotal - quantidadeReservada);

        return new DisponibilidadeResponseDto(
                jogo.getId(),
                jogo.getNome(),
                inicio,
                fim,
                quantidadeTotal,
                quantidadeReservada,
                quantidadeDisponivel,
                quantidadeDisponivel > 0
        );
    }

    public OrcamentoResponseDto calcularOrcamento(
            Integer idJogo,
            int dias,
            ModalidadeAluguel modalidade
    ) {
        if (dias <= 0) {
            throw new JogoInvalidoException("A quantidade de dias deve ser maior que zero");
        }

        Jogo jogo = buscarPorId(idJogo);
        if (jogo.getValorAluguelDiaria() == null) {
            throw new JogoInvalidoException("O jogo não possui valor de diária");
        }

        ModalidadeAluguel modalidadeEfetiva = modalidade == null
                ? ModalidadeAluguel.PADRAO
                : modalidade;

        BigDecimal valorTotal = contextoCalculoAluguel.calcular(jogo, dias, modalidadeEfetiva);

        return new OrcamentoResponseDto(
                jogo.getId(),
                jogo.getNome(),
                BigDecimal.valueOf(jogo.getValorAluguelDiaria()),
                dias,
                modalidadeEfetiva,
                valorTotal
        );
    }

    public List<TipoJogo> listarTipos() {
        return tipoJogoRepository.findAll();
    }

    public List<Genero> listarGeneros() {
        return generoRepository.findAll();
    }

    @Transactional
    public Jogo criar(Jogo jogo) {
        validarJogadores(jogo);

        jogo.setTipoJogo(buscarTipoJogo(jogo.getTipoJogo()));
        jogo.setGeneros(buscarGeneros(jogo.getGeneros()));

        Jogo jogoSalvo = jogoRepository.save(jogo);
        jogoSalvo.setQuantidade(0);

        return jogoSalvo;
    }

    @Transactional
    public Jogo atualizar(Integer id, Jogo jogo) {
        Jogo jogoExistente = buscarPorId(id);
        validarJogadores(jogo);

        jogoExistente.setNome(jogo.getNome());
        jogoExistente.setValorAluguelDiaria(jogo.getValorAluguelDiaria());
        jogoExistente.setMinJogadores(jogo.getMinJogadores());
        jogoExistente.setMaxJogadores(jogo.getMaxJogadores());
        jogoExistente.setIdadeMin(jogo.getIdadeMin());
        jogoExistente.setTipoJogo(buscarTipoJogo(jogo.getTipoJogo()));

        // Campos opcionais só mudam quando enviados; um PUT parcial não apaga dados.
        if (jogo.getDescricao() != null) {
            jogoExistente.setDescricao(jogo.getDescricao());
        }
        if (jogo.getEditora() != null) {
            jogoExistente.setEditora(jogo.getEditora());
        }
        if (jogo.getImagemUrl() != null) {
            jogoExistente.setImagemUrl(jogo.getImagemUrl());
        }

        if (jogo.getGeneros() != null && !jogo.getGeneros().isEmpty()) {
            jogoExistente.setGeneros(buscarGeneros(jogo.getGeneros()));
        }

        return jogoRepository.save(jogoExistente);
    }

    @Transactional
    public void deletar(Integer id) {
        Jogo jogo = buscarPorId(id);
        jogoRepository.delete(jogo);
    }

    public List<Exemplar> listarExemplares(Integer idJogo) {
        buscarPorId(idJogo);
        return exemplarRepository.findByJogoId(idJogo);
    }

    @Transactional
    public Exemplar adicionarExemplar(Integer idJogo, Exemplar exemplar) {
        Jogo jogo = buscarPorId(idJogo);

        if (exemplar == null || exemplar.getCodigoJogo() == null || exemplar.getCodigoJogo().isBlank()) {
            throw new JogoInvalidoException("Informe o código do exemplar");
        }
        if (exemplar.getEstadoConservacao() == null || exemplar.getEstadoConservacao().isBlank()) {
            throw new JogoInvalidoException("Informe o estado de conservação do exemplar");
        }

        exemplar.setCodigoJogo(exemplar.getCodigoJogo().trim());
        exemplar.setEstadoConservacao(exemplar.getEstadoConservacao().trim());
        if (exemplar.getStatus() == null || exemplar.getStatus().isBlank()) {
            exemplar.setStatus("Disponível");
        }
        if (exemplar.getDataAquisicao() == null) {
            exemplar.setDataAquisicao(LocalDateTime.now());
        }
        exemplar.setJogo(jogo);

        return exemplarRepository.save(exemplar);
    }

    @Transactional
    public void removerExemplar(Integer idJogo, Integer idExemplar) {
        Jogo jogo = buscarPorId(idJogo);

        Exemplar exemplar = exemplarRepository.findById(idExemplar)
                .orElseThrow(() -> new ExemplarNaoEncontradoException("Exemplar não encontrado"));

        if (exemplar.getJogo() == null || !jogo.getId().equals(exemplar.getJogo().getId())) {
            throw new ExemplarNaoEncontradoException("Exemplar não pertence ao jogo informado");
        }

        if (!statusDisponivel(exemplar.getStatus())) {
            throw new ExemplarIndisponivelException("Exemplar não está disponível para remoção");
        }

        exemplarRepository.delete(exemplar);
    }

    private boolean statusDisponivel(String status) {
        if (status == null) {
            return false;
        }

        String normalizado = Normalizer.normalize(status, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .trim()
                .toUpperCase(Locale.ROOT);

        return "DISPONIVEL".equals(normalizado);
    }

    private void preencherQuantidade(List<Jogo> jogos) {
        for (Jogo jogo : jogos) {
            jogo.setQuantidade((int) exemplarRepository.countByJogoId(jogo.getId()));
        }
    }

    private void validarJogadores(Jogo jogo) {
        if (jogo.getMinJogadores() == null || jogo.getMaxJogadores() == null) {
            throw new JogoInvalidoException("Informe a quantidade mínima e máxima de jogadores");
        }

        if (jogo.getMinJogadores() > jogo.getMaxJogadores()) {
            throw new JogoInvalidoException("A quantidade mínima de jogadores não pode ser maior que a máxima");
        }
    }

    private TipoJogo buscarTipoJogo(TipoJogo tipoJogo) {
        if (tipoJogo == null || tipoJogo.getId() == null) {
            throw new JogoInvalidoException("Tipo de jogo não informado");
        }

        TipoJogo tipoJogoEncontrado = tipoJogoRepository.findById(tipoJogo.getId()).orElse(null);
        if (tipoJogoEncontrado == null) {
            throw new JogoInvalidoException("Tipo de jogo não encontrado");
        }

        return tipoJogoEncontrado;
    }

    private List<Genero> buscarGeneros(List<Genero> generos) {
        List<Genero> generosEncontrados = new ArrayList<>();

        if (generos == null) {
            return generosEncontrados;
        }

        for (Genero genero : generos) {
            if (genero == null || genero.getId() == null) {
                throw new JogoInvalidoException("Gênero não informado");
            }

            Genero generoEncontrado = generoRepository.findById(genero.getId()).orElse(null);
            if (generoEncontrado == null) {
                throw new JogoInvalidoException("Gênero não encontrado");
            }

            generosEncontrados.add(generoEncontrado);
        }

        return generosEncontrados;
    }
}
