package ifsuldeminas.edu.br.documentos.api;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.Indicadores;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.PaginaResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.PedirCorrecao;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.RegistroAcademicoEntrada;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.RegistroAcademicoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoResposta;
import ifsuldeminas.edu.br.documentos.security.UsuarioAutenticado;
import ifsuldeminas.edu.br.documentos.service.AtendimentoService;
import ifsuldeminas.edu.br.documentos.service.RegistroAcademicoService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Área da secretaria (SERVIDOR e ADMINISTRADOR; a regra de acesso está no SecurityConfig). */
@RestController
public class AtendimentoController {
    private final AtendimentoService atendimento;
    private final RegistroAcademicoService registros;

    public AtendimentoController(AtendimentoService atendimento, RegistroAcademicoService registros) {
        this.atendimento = atendimento;
        this.registros = registros;
    }

    @GetMapping("/atendimento/fila")
    public PaginaResposta<SolicitacaoResposta> fila(@RequestParam(required = false) String status,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size) {
        return atendimento.fila(status, page, size);
    }

    @PostMapping("/atendimento/{protocolo}/iniciar-analise")
    public SolicitacaoResposta iniciarAnalise(@AuthenticationPrincipal Jwt jwt, @PathVariable String protocolo) {
        return atendimento.iniciarAnalise(UsuarioAutenticado.de(jwt), protocolo);
    }

    @PostMapping("/atendimento/{protocolo}/pedir-correcao")
    public SolicitacaoResposta pedirCorrecao(@AuthenticationPrincipal Jwt jwt, @PathVariable String protocolo,
                                             @Valid @RequestBody PedirCorrecao dados) {
        return atendimento.pedirCorrecao(UsuarioAutenticado.de(jwt), protocolo, dados.motivo());
    }

    @PostMapping("/atendimento/{protocolo}/emitir")
    public SolicitacaoResposta emitir(@AuthenticationPrincipal Jwt jwt, @PathVariable String protocolo) {
        return atendimento.emitir(UsuarioAutenticado.de(jwt), protocolo);
    }

    @GetMapping("/atendimento/indicadores")
    public Indicadores indicadores() {
        return atendimento.indicadores();
    }

    @GetMapping("/atendimento/registros-academicos/{cpf}")
    public RegistroAcademicoResposta obterRegistro(@PathVariable String cpf) {
        return registros.obter(cpf);
    }

    @PutMapping("/atendimento/registros-academicos/{cpf}")
    public RegistroAcademicoResposta salvarRegistro(@PathVariable String cpf,
                                                    @Valid @RequestBody RegistroAcademicoEntrada dados) {
        return registros.salvar(cpf, dados);
    }
}
