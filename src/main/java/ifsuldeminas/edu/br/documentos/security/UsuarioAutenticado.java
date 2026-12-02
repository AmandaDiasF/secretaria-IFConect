package ifsuldeminas.edu.br.documentos.security;

import ifsuldeminas.edu.br.documentos.domain.Perfil;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.UUID;

/** Quem está logado, lido do token do ifsistem-auth. A chave do usuário é o "sub" (UUID). */
public record UsuarioAutenticado(UUID id, String cpf, String nome, Perfil perfil) {

    public static UsuarioAutenticado de(Jwt jwt) {
        UUID id;
        try {
            id = UUID.fromString(jwt.getSubject());
        } catch (RuntimeException e) {
            throw new AccessDeniedException("Token sem identificação de usuário válida.");
        }
        String cpf = jwt.getClaimAsString("cpf");
        cpf = cpf == null ? "" : cpf.replaceAll("\\D", "");
        String nome = jwt.getClaimAsString("nome");
        return new UsuarioAutenticado(id, cpf, nome == null ? "" : nome, Perfil.deClaim(jwt.getClaimAsString("perfil")));
    }

    public boolean atendeSecretaria() {
        return perfil != null && perfil.atendeSecretaria();
    }
}
