package ifsuldeminas.edu.br.documentos.api;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.ValidacaoResposta;
import ifsuldeminas.edu.br.documentos.service.ValidacaoPublicaService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Endpoints sem login: validação do QR Code e health check (Render e cron-job.org). */
@RestController
public class PublicController {
    private final ValidacaoPublicaService validacao;

    public PublicController(ValidacaoPublicaService validacao) {
        this.validacao = validacao;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/public/validar/{codigo}")
    public ValidacaoResposta validar(@PathVariable String codigo, HttpServletRequest request) {
        return validacao.validar(codigo, origem(request));
    }

    /**
     * Atrás do proxy da Render o IP do cliente vem em X-Forwarded-For. Usamos o último valor
     * (o que o proxy acrescentou), pois os anteriores podem ser forjados pelo cliente.
     */
    private static String origem(HttpServletRequest request) {
        String encaminhado = request.getHeader("X-Forwarded-For");
        if (encaminhado != null && !encaminhado.isBlank()) {
            String[] ips = encaminhado.split(",");
            return ips[ips.length - 1].trim();
        }
        return request.getRemoteAddr();
    }
}
