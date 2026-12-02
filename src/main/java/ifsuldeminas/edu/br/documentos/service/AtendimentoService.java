package ifsuldeminas.edu.br.documentos.service;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.Indicadores;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.PaginaResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.TotalPorTipo;
import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.NaoEncontradoException;
import ifsuldeminas.edu.br.documentos.domain.Prioridade;
import ifsuldeminas.edu.br.documentos.domain.RegraNegocioException;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import ifsuldeminas.edu.br.documentos.domain.TipoDocumento;
import ifsuldeminas.edu.br.documentos.factory.CodigoAutenticacao;
import ifsuldeminas.edu.br.documentos.repository.RegistroAcademicoRepository;
import ifsuldeminas.edu.br.documentos.repository.SolicitacaoRepository;
import ifsuldeminas.edu.br.documentos.security.UsuarioAutenticado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Fluxo da secretaria: fila, análise, correção, emissão e indicadores. */
@Service
public class AtendimentoService {
    private final SolicitacaoRepository solicitacoes;
    private final RegistroAcademicoRepository registros;
    private final NotificacaoService notificacoes;
    private final EmissaoSupport apoio;
    private final Clock clock;

    public AtendimentoService(SolicitacaoRepository solicitacoes, RegistroAcademicoRepository registros,
                              NotificacaoService notificacoes, EmissaoSupport apoio, Clock clock) {
        this.solicitacoes = solicitacoes;
        this.registros = registros;
        this.notificacoes = notificacoes;
        this.apoio = apoio;
        this.clock = clock;
    }

    /**
     * @param status PENDENTES (padrão, ordenado por prioridade e prazo), TODOS ou um status específico.
     */
    @Transactional(readOnly = true)
    public PaginaResposta<SolicitacaoResposta> fila(String status, int pagina, int tamanho) {
        int p = Math.max(pagina, 0);
        int t = Math.min(Math.max(tamanho, 1), 100);
        Sort maisRecentes = Sort.by(Sort.Direction.DESC, "criadoEm");
        Page<Solicitacao> resultado;
        if (status == null || status.isBlank() || status.equalsIgnoreCase("PENDENTES")) {
            Pageable porUrgencia = PageRequest.of(p, t, Sort.by(
                    Sort.Order.asc("prioridadeOrdem"), Sort.Order.asc("prazo"), Sort.Order.asc("criadoEm")));
            resultado = solicitacoes.findByStatusIn(StatusSolicitacao.PENDENTES, porUrgencia);
        } else if (status.equalsIgnoreCase("TODOS")) {
            resultado = solicitacoes.findAll(PageRequest.of(p, t, maisRecentes));
        } else {
            resultado = solicitacoes.findByStatusIn(List.of(statusDe(status)), PageRequest.of(p, t, maisRecentes));
        }
        LocalDate hoje = LocalDate.now(clock);
        return new PaginaResposta<>(
                resultado.getContent().stream().map(s -> SolicitacaoResposta.de(s, hoje)).toList(),
                resultado.getNumber(), resultado.getSize(), resultado.getTotalElements(), resultado.getTotalPages());
    }

    @Transactional
    public SolicitacaoResposta iniciarAnalise(UsuarioAutenticado servidor, String protocolo) {
        Solicitacao s = carregar(protocolo);
        StatusSolicitacao antes = s.getStatus();
        String nome = nomeDe(servidor);
        s.iniciarAnalise(nome, OffsetDateTime.now(clock));
        apoio.registrarHistorico(s, antes, nome, "Análise iniciada pela secretaria.");
        notificacoes.registrar(s.getSolicitanteId(), "Seu pedido " + protocolo + " (" + s.getTipo().nome()
                + ") entrou em análise pela secretaria.", "Status");
        return SolicitacaoResposta.de(s, LocalDate.now(clock));
    }

    @Transactional
    public SolicitacaoResposta pedirCorrecao(UsuarioAutenticado servidor, String protocolo, String motivo) {
        Solicitacao s = carregar(protocolo);
        StatusSolicitacao antes = s.getStatus();
        String nome = nomeDe(servidor);
        s.pedirCorrecao(nome, motivo, OffsetDateTime.now(clock));
        apoio.registrarHistorico(s, antes, nome, s.getMotivoCorrecao());
        notificacoes.registrar(s.getSolicitanteId(), "Correção solicitada no pedido " + protocolo + ": "
                + s.getMotivoCorrecao(), "Aviso");
        return SolicitacaoResposta.de(s, LocalDate.now(clock));
    }

    @Transactional
    public SolicitacaoResposta emitir(UsuarioAutenticado servidor, String protocolo) {
        Solicitacao s = carregar(protocolo);
        StatusSolicitacao antes = s.getStatus();
        String nome = nomeDe(servidor);
        String codigo = apoio.gerarCodigoUnico();
        s.emitir(nome, codigo, OffsetDateTime.now(clock));
        // O documento sai com os dados acadêmicos vigentes na data da emissão.
        registros.findById(s.getSolicitanteCpf()).ifPresent(s::atualizarDadosAcademicos);
        apoio.registrarHistorico(s, antes, nome, "Documento emitido pela secretaria.");
        notificacoes.registrar(s.getSolicitanteId(), s.getTipo().nome() + " (" + protocolo
                + ") liberado. Código: " + CodigoAutenticacao.formatar(codigo) + ".", "Emissão");
        return SolicitacaoResposta.de(s, LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public Indicadores indicadores() {
        List<StatusSolicitacao> pendentes = StatusSolicitacao.PENDENTES;
        LocalDate hoje = LocalDate.now(clock);
        List<Solicitacao> manuaisFinalizadas = solicitacoes
                .findTop200ByModoAndStatusOrderByEmitidoEmDesc(ModoEmissao.MANUAL, StatusSolicitacao.FINALIZADA);
        Double horas = manuaisFinalizadas.isEmpty() ? null : arredondar(manuaisFinalizadas.stream()
                .mapToLong(s -> Duration.between(s.getCriadoEm(), s.getEmitidoEm()).toMinutes())
                .average().orElse(0) / 60.0);
        List<TotalPorTipo> porTipo = solicitacoes.contarPorTipo().stream()
                .map(l -> new TotalPorTipo(((TipoDocumento) l[0]).name(), ((TipoDocumento) l[0]).nome(), (Long) l[1]))
                .sorted(Comparator.comparingLong(TotalPorTipo::total).reversed())
                .toList();
        return new Indicadores(
                solicitacoes.countByStatusIn(pendentes),
                solicitacoes.countByStatusInAndPrioridade(pendentes, Prioridade.ALTA),
                solicitacoes.countByModoAndStatus(ModoEmissao.IMEDIATA, StatusSolicitacao.FINALIZADA),
                solicitacoes.countByStatusInAndPrazoBefore(pendentes, hoje),
                horas, porTipo);
    }

    private Solicitacao carregar(String protocolo) {
        return solicitacoes.findByProtocolo(protocolo)
                .orElseThrow(() -> new NaoEncontradoException("Pedido não encontrado."));
    }

    private static StatusSolicitacao statusDe(String valor) {
        return Arrays.stream(StatusSolicitacao.values())
                .filter(s -> s.name().equalsIgnoreCase(valor.trim()))
                .findFirst()
                .orElseThrow(() -> new RegraNegocioException("Status inválido: " + valor));
    }

    private static String nomeDe(UsuarioAutenticado servidor) {
        return servidor.nome().isBlank() ? "Secretaria" : servidor.nome();
    }

    private static double arredondar(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
