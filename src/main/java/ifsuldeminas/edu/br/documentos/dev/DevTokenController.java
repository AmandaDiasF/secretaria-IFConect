package ifsuldeminas.edu.br.documentos.dev;

import ifsuldeminas.edu.br.documentos.domain.Perfil;
import ifsuldeminas.edu.br.documentos.domain.RegraNegocioException;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** SOMENTE perfil "dev": gera um token de teste com as mesmas claims do ifsistem-auth. */
@RestController
@Profile("dev")
public class DevTokenController {
    private final JwtEncoder encoder;

    public DevTokenController(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public record Pedido(String cpf, String nome, String perfil) {
    }

    @PostMapping("/dev/token")
    public Map<String, Object> token(@RequestBody Pedido pedido) {
        Perfil perfil = Perfil.deClaim(pedido.perfil());
        if (perfil == null || pedido.cpf() == null || pedido.cpf().replaceAll("\\D", "").length() != 11) {
            throw new RegraNegocioException("Informe cpf (11 dígitos), nome e perfil (ALUNO, PROFESSOR, SERVIDOR ou ADMINISTRADOR).");
        }
        String cpf = pedido.cpf().replaceAll("\\D", "");
        // Mesmo CPF gera sempre o mesmo "sub", como no auth real.
        String sub = UUID.nameUUIDFromBytes(("dev-" + cpf).getBytes(StandardCharsets.UTF_8)).toString();
        Instant agora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(sub)
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600))
                .claim("cpf", cpf)
                .claim("nome", pedido.nome() == null ? "" : pedido.nome())
                .claim("perfil", perfil.name())
                .build();
        String jwt = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
                .getTokenValue();
        return Map.of("access_token", jwt, "token_type", "Bearer", "expires_in", 3600, "sub", sub);
    }
}
