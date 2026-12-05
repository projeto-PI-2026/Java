package com.nexatech.bodogami.service;

import com.nexatech.bodogami.dto.Cliente.*;
import com.nexatech.bodogami.entity.Cliente;
import com.nexatech.bodogami.repository.*;
import com.nexatech.bodogami.service.strategy.ClienteServiceStrategy;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.nexatech.bodogami.config.GerenciadorTokenJwt;
import com.nexatech.bodogami.dto.LoginRequestDto;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Service
public class ClienteService implements ClienteServiceStrategy {

    private final GerenciadorTokenJwt gerenciadorTokenJwt;

    private final ClienteRepository clienteRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private final JogoRepository jogoRepository;

    private final ItemAluguelRepository itemAluguelRepository;

    private final GeneroRepository generoRepository;
    private final TipoJogoRepository tipoJogoRepository;

    public ClienteService(GerenciadorTokenJwt gerenciadorTokenJwt, ClienteRepository clienteRepository, JogoRepository jogoRepository, ItemAluguelRepository itemAluguelRepository, GeneroRepository generoRepository, TipoJogoRepository tipoJogoRepository) {
        this.gerenciadorTokenJwt = gerenciadorTokenJwt;
        this.clienteRepository = clienteRepository;
        this.jogoRepository = jogoRepository;
        this.itemAluguelRepository = itemAluguelRepository;
        this.generoRepository = generoRepository;
        this.tipoJogoRepository = tipoJogoRepository;
    }

    public ClienteResponseDto cadastrar(ClienteRequestDto dto) {

        String cpf = dto.getCpf() == null ? null : dto.getCpf().replaceAll("\\D", "");

        LocalDate hoje = LocalDate.now();
        LocalDate nascimento = dto.getDataNascimento();

        if (nascimento == null || nascimento.isAfter(hoje)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Data de nascimento inválida");
        }

        int idade = Period.between(nascimento, hoje).getYears();

        if (idade < 18) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O cliente deve ter pelo menos 18 anos"
            );
        }

        if (clienteRepository.existsByCpf(cpf)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "CPF já cadastrado");
        }

        if (clienteRepository.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "E-mail já cadastrado");
        }

        if (!Boolean.TRUE.equals(dto.getAceitouTermo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "É necessário aceitar o termo de locação");
        }

        Cliente cliente = new Cliente();

        cliente.setNome(dto.getNome());
        cliente.setCpf(cpf);
        cliente.setDataNascimento(dto.getDataNascimento());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setSenha(passwordEncoder.encode(dto.getSenha()));
        cliente.setLogradouro(dto.getLogradouro());
        cliente.setBairro(dto.getBairro());
        cliente.setCidade(dto.getCidade());

        cliente.setTermoAceitoEm(LocalDateTime.now());

        Cliente clienteSalvo = clienteRepository.save(cliente);

        ClienteResponseDto resposta = new ClienteResponseDto();

        resposta.setId(clienteSalvo.getId());
        resposta.setNome(clienteSalvo.getNome());
        resposta.setCpf(clienteSalvo.getCpf());
        resposta.setDataNascimento(clienteSalvo.getDataNascimento());
        resposta.setEmail(clienteSalvo.getEmail());
        resposta.setTelefone(clienteSalvo.getTelefone());
        resposta.setLogradouro(clienteSalvo.getLogradouro());
        resposta.setBairro(clienteSalvo.getBairro());
        resposta.setCidade(clienteSalvo.getCidade());
        resposta.setTermoAceitoEm(clienteSalvo.getTermoAceitoEm());

        return resposta;
    }

    public String login(LoginRequestDto dto) {

        Cliente cliente = clienteRepository.findByEmail(dto.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha incorretos"
                ));

        if (!passwordEncoder.matches(dto.getSenha(), cliente.getSenha())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha incorretos"
            );
        }

        return gerenciadorTokenJwt.gerarToken(
                cliente.getId(),
                cliente.getEmail(),
                "CLIENTE"
        );
    }

    @Override
    public InicioClienteResponseDto buscarInicio() {

        Long totalJogos = jogoRepository.count();

        return new InicioClienteResponseDto(totalJogos);
    }

    @Override
    public List<JogoPopularClienteResponseDto> buscarJogosPopulares() {
        return itemAluguelRepository.buscarJogosPopulares(
                (Pageable) PageRequest.of(0, 8)
        );
    }


    @Override
    public CategoriasClienteResponseDto buscarCategorias() {

        List<CategoriaClienteResponseDto> generos = new java.util.ArrayList<>();

        generoRepository.findAll().forEach(genero -> {
            generos.add(new CategoriaClienteResponseDto(
                    genero.getId(),
                    genero.getNome(),
                    genero.getDescricao()
            ));
        });

        List<CategoriaClienteResponseDto> tiposJogo = new java.util.ArrayList<>();

        tipoJogoRepository.findAll().forEach(tipo -> {
            tiposJogo.add(new CategoriaClienteResponseDto(
                    tipo.getId(),
                    tipo.getNome_tipo(),
                    tipo.getDescricao()
            ));
        });

        return new CategoriasClienteResponseDto(generos, tiposJogo);
    }

    @Override
    public List<JogoPopularClienteResponseDto> buscarRecomendacoes() {
        return itemAluguelRepository.buscarJogosPopulares(
                PageRequest.of(1, 8)
        );
    }

}