package ifsuldeminas.edu.br.documentos.api;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.NotificacaoResposta;
import ifsuldeminas.edu.br.documentos.security.UsuarioAutenticado;
import ifsuldeminas.edu.br.documentos.service.NotificacaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class NotificacaoController {
    private final NotificacaoService service;

    public NotificacaoController(NotificacaoService service) {
        this.service = service;
    }

    @GetMapping("/notificacoes")
    public List<NotificacaoResposta> listar(@AuthenticationPrincipal Jwt jwt) {
        return service.listar(UsuarioAutenticado.de(jwt).id());
    }

    @PatchMapping("/notificacoes/ler-todas")
    public ResponseEntity<Void> lerTodas(@AuthenticationPrincipal Jwt jwt) {
        service.marcarTodasComoLidas(UsuarioAutenticado.de(jwt).id());
        return ResponseEntity.noContent().build();
    }
}
