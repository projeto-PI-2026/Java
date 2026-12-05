package com.nexatech.bodogami.config;

import org.springframework.context.annotation.Bean;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final AutenticacaoFilter autenticacaoFilter;

    public SecurityConfig(AutenticacaoFilter autenticacaoFilter) {
        this.autenticacaoFilter = autenticacaoFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf.disable())
                .headers(headers ->
                        headers.frameOptions(frame -> frame.sameOrigin())
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // dispatch interno de erros (400, 404, 409...)
                        .requestMatchers("/error").permitAll()

                        // login e logout
                        .requestMatchers(
                                "/clientes/login",
                                "/usuarios/login",
                                "/clientes/logout",
                                "/usuarios/logout"
                        ).permitAll()

                        // cadastros públicos já existentes
                        .requestMatchers(
                                HttpMethod.POST,
                                "/clientes",
                                "/usuarios"
                        ).permitAll()

                        // console H2 para desenvolvimento
                        .requestMatchers("/h2-console/**").permitAll()

                        // metricas para o Grafana Alloy (scrape interno)
                        .requestMatchers(
                                "/actuator/health",
                                "/actuator/health/**",
                                "/actuator/prometheus"
                        ).permitAll()

                        // documentação (Swagger / OpenAPI)
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/configuration/ui",
                                "/configuration/security",
                                "/webjars/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // catálogo de jogos: leitura pública; exemplares são restritos à equipe
                        .requestMatchers(HttpMethod.GET, "/jogos/*/exemplares").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.GET, "/jogos/**").permitAll()

                        // gestão do acervo (escrita): apenas funcionário
                        .requestMatchers(HttpMethod.POST, "/jogos/**").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.PUT, "/jogos/**").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.DELETE, "/jogos/**").hasRole("USUARIO")

                        // pedidos: cliente cria/consulta os seus; funcionário consulta por código
                        .requestMatchers(HttpMethod.GET, "/pedidos/codigo/**").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.POST, "/pedidos/*/checklist").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.GET, "/pedidos/*/checklist").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.POST, "/pedidos/*/pagamento").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.POST, "/pedidos/*/devolucao").hasRole("USUARIO")
                        .requestMatchers(HttpMethod.POST, "/pedidos").hasAnyRole("CLIENTE", "USUARIO")
                        .requestMatchers("/pedidos/**").hasAnyRole("CLIENTE", "USUARIO")

                        // aluguéis: cliente vê os seus; atrasados é operação interna
                        .requestMatchers(HttpMethod.GET, "/alugueis/atrasados").hasRole("USUARIO")
                        .requestMatchers("/alugueis/**").hasAnyRole("CLIENTE", "USUARIO")

                        // rotas exclusivas de cada tipo de conta
                        .requestMatchers(HttpMethod.GET, "/clientes/*/inadimplencia")
                        .hasAnyRole("CLIENTE", "USUARIO")
                        .requestMatchers("/clientes/**").hasRole("CLIENTE")
                        .requestMatchers("/usuarios/**").hasRole("USUARIO")

                        // outras rotas exigem autenticação
                        .anyRequest().authenticated()
                )
                .addFilterBefore(
                        autenticacaoFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracao = new CorsConfiguration();

        configuracao.setAllowedOrigins(List.of(
                "http://127.0.0.1:5500",
                "http://localhost:5500",
                "http://127.0.0.1:5173",
                "http://localhost:5173"
        ));

        configuracao.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"
        ));

        configuracao.setAllowedHeaders(List.of("*"));
        configuracao.setAllowCredentials(true);
        configuracao.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource origem =
                new UrlBasedCorsConfigurationSource();

        origem.registerCorsConfiguration("/**", configuracao);

        return origem;
    }
}