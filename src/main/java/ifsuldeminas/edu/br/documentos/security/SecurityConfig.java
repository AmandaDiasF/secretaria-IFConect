package ifsuldeminas.edu.br.documentos.security;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        AuthenticationEntryPoint naoAutenticado = (req, res, ex) ->
                escreverErro(
                        res,
                        HttpServletResponse.SC_UNAUTHORIZED,
                        "Sessão ausente ou expirada. Entre novamente."
                );

        AccessDeniedHandler semPermissao = (req, res, ex) ->
                escreverErro(
                        res,
                        HttpServletResponse.SC_FORBIDDEN,
                        "Seu perfil não tem acesso a esta ação."
                );

        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()

                        .requestMatchers(
                                "/health",
                                "/error",
                                "/public/**",
                                "/dev/**"
                        )
                        .permitAll()

                        .requestMatchers("/atendimento/**")
                        .hasAnyRole("SERVIDOR", "ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/solicitacoes/*/corrigir"
                        )
                        .hasRole("ALUNO")

                        .requestMatchers(HttpMethod.POST, "/solicitacoes")
                        .hasAnyRole("ALUNO", "ADMINISTRADOR")

                        .anyRequest()
                        .authenticated()
                )
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt ->
                                jwt.jwtAuthenticationConverter(conversorDePerfil())
                        )
                        .authenticationEntryPoint(naoAutenticado)
                        .accessDeniedHandler(semPermissao)
                )
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(naoAutenticado)
                        .accessDeniedHandler(semPermissao)
                )
                .build();
    }

    private JwtAuthenticationConverter conversorDePerfil() {
        JwtGrantedAuthoritiesConverter autoridades =
                new JwtGrantedAuthoritiesConverter();

        autoridades.setAuthoritiesClaimName("perfil");
        autoridades.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor =
                new JwtAuthenticationConverter();

        conversor.setJwtGrantedAuthoritiesConverter(autoridades);

        return conversor;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins}") String origens
    ) {
        List<String> lista = Arrays.stream(origens.split(","))
                .map(String::trim)
                .filter(o -> !o.isEmpty())
                .toList();

        CorsConfiguration cors = new CorsConfiguration();

        cors.setAllowedOrigins(lista);

        cors.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        cors.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        cors.setExposedHeaders(
                List.of("Content-Disposition")
        );

        cors.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource fonte =
                new UrlBasedCorsConfigurationSource();

        fonte.registerCorsConfiguration("/**", cors);

        return fonte;
    }

    private static void escreverErro(
            HttpServletResponse res,
            int status,
            String mensagem
    ) throws IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");

        res.getWriter().write(
                "{\"status\":" + status
                        + ",\"erro\":\"" + mensagem + "\"}"
        );
    }
}