package ifsuldeminas.edu.br.documentos.security;

import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import ifsuldeminas.edu.br.documentos.domain.Perfil;

/** Quem está logado, lido do token do ifsistem-auth. */
public record UsuarioAutenticado(
        UUID id,
        String cpf,
        String nome,
        Perfil perfil,
        String matricula
) {

    // Mantém compatibilidade com chamadas que usam os quatro campos antigos.
    public UsuarioAutenticado(
            UUID id,
            String cpf,
            String nome,
            Perfil perfil
    ) {
        this(id, cpf, nome, perfil, "");
    }

    public static UsuarioAutenticado de(Jwt jwt) {
        UUID id;

        try {
            id = UUID.fromString(jwt.getSubject());
        } catch (RuntimeException e) {
            throw new AccessDeniedException(
                    "Token sem identificação de usuário válida."
            );
        }

        String cpf = jwt.getClaimAsString("cpf");
        cpf = cpf == null ? "" : cpf.replaceAll("\\D", "");

        String nome = jwt.getClaimAsString("nome");

        String matricula = jwt.getClaimAsString("matricula");
        matricula = matricula == null ? "" : matricula.trim();

        return new UsuarioAutenticado(
                id,
                cpf,
                nome == null ? "" : nome,
                Perfil.deClaim(jwt.getClaimAsString("perfil")),
                matricula
        );
    }

    public boolean atendeSecretaria() {
        return perfil != null && perfil.atendeSecretaria();
    }
}