package ifsuldeminas.edu.br.documentos.api;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.CorrigirSolicitacao;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.CriarSolicitacao;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.DocumentoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.Eu;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoDetalhe;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.TipoDocumentoResposta;
import ifsuldeminas.edu.br.documentos.security.UsuarioAutenticado;
import ifsuldeminas.edu.br.documentos.service.SolicitacaoService;
import jakarta.validation.Valid;

/** Área do solicitante (aluno/egresso). */
@RestController
public class SolicitacaoController {

    private final SolicitacaoService service;

    public SolicitacaoController(SolicitacaoService service) {
        this.service = service;
    }

    @GetMapping("/me")
    public Eu eu(@AuthenticationPrincipal Jwt jwt) {
        UsuarioAutenticado u = UsuarioAutenticado.de(jwt);

        return new Eu(
                u.id().toString(),
                u.nome(),
                u.cpf(),
                u.perfil() == null ? null : u.perfil().name()
        );
    }

    @GetMapping("/tipos-documento")
    public List<TipoDocumentoResposta> tipos() {
        return service.tipos();
    }

    @PostMapping("/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResposta criar(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CriarSolicitacao dados
    ) {
        return service.criar(
                UsuarioAutenticado.de(jwt),
                dados
        );
    }

    @GetMapping("/solicitacoes/minhas")
    public List<SolicitacaoResposta> minhas(
            @AuthenticationPrincipal Jwt jwt
    ) {
        return service.minhas(
                UsuarioAutenticado.de(jwt).id()
        );
    }

    @GetMapping("/solicitacoes/{protocolo}")
    public SolicitacaoDetalhe detalhe(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String protocolo
    ) {
        return service.detalhe(
                UsuarioAutenticado.de(jwt),
                protocolo
        );
    }

    @PostMapping("/solicitacoes/{protocolo}/corrigir")
    public SolicitacaoResposta corrigir(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String protocolo,
            @Valid @RequestBody CorrigirSolicitacao dados
    ) {
        return service.corrigir(
                UsuarioAutenticado.de(jwt),
                protocolo,
                dados
        );
    }

    @GetMapping("/solicitacoes/{protocolo}/documento")
    public DocumentoResposta documento(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String protocolo
    ) {
        return service.documento(
                UsuarioAutenticado.de(jwt),
                protocolo
        );
    }
}