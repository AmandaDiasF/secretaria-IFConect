package ifsuldeminas.edu.br.documentos.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.CorrigirSolicitacao;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.CriarSolicitacao;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.DisciplinaResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.DocumentoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.HistoricoItem;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoDetalhe;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.SolicitacaoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.TipoDocumentoResposta;
import ifsuldeminas.edu.br.documentos.api.DocumentosDtos.Titular;
import ifsuldeminas.edu.br.documentos.domain.ModoEmissao;
import ifsuldeminas.edu.br.documentos.domain.NaoEncontradoException;
import ifsuldeminas.edu.br.documentos.domain.Perfil;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.RegraNegocioException;
import ifsuldeminas.edu.br.documentos.domain.SituacaoAluno;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import ifsuldeminas.edu.br.documentos.domain.TipoDocumento;
import ifsuldeminas.edu.br.documentos.factory.CodigoAutenticacao;
import ifsuldeminas.edu.br.documentos.factory.SolicitacaoFactory;
import ifsuldeminas.edu.br.documentos.repository.HistoricoStatusRepository;
import ifsuldeminas.edu.br.documentos.repository.RegistroAcademicoRepository;
import ifsuldeminas.edu.br.documentos.repository.SolicitacaoRepository;
import ifsuldeminas.edu.br.documentos.security.UsuarioAutenticado;

/** Pedidos do próprio solicitante: abrir, corrigir, acompanhar e ver o documento emitido. */
@Service
public class SolicitacaoService {

    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SolicitacaoRepository solicitacoes;
    private final HistoricoStatusRepository historico;
    private final RegistroAcademicoRepository registros;
    private final NotificacaoService notificacoes;
    private final SolicitacaoFactory factory;
    private final EmissaoSupport apoio;
    private final Clock clock;
    private final String urlValidacao;

    public SolicitacaoService(
            SolicitacaoRepository solicitacoes,
            HistoricoStatusRepository historico,
            RegistroAcademicoRepository registros,
            NotificacaoService notificacoes,
            SolicitacaoFactory factory,
            EmissaoSupport apoio,
            Clock clock,
            @Value("${app.validacao.url-base}") String urlValidacao
    ) {
        this.solicitacoes = solicitacoes;
        this.historico = historico;
        this.registros = registros;
        this.notificacoes = notificacoes;
        this.factory = factory;
        this.apoio = apoio;
        this.clock = clock;
        this.urlValidacao = urlValidacao;
    }

    public List<TipoDocumentoResposta> tipos() {
        return Arrays.stream(TipoDocumento.values())
                .map(TipoDocumentoResposta::de)
                .toList();
    }

    @Transactional
    public SolicitacaoResposta criar(
            UsuarioAutenticado usuario,
            CriarSolicitacao dados
    ) {
        if (usuario.perfil() != Perfil.ALUNO) {
            throw new AccessDeniedException(
                    "Somente estudantes e egressos solicitam estes documentos."
            );
        }

        OffsetDateTime agora = OffsetDateTime.now(clock);
        String emailInformado = extrairEmailInformado(dados.observacoes());

        RegistroAcademico registro = registros.findById(usuario.cpf())
                .orElseGet(() -> {
                    RegistroAcademico novo =
                            new RegistroAcademico(usuario.cpf());

                         novo.atualizar(
                                usuario.matricula(),
                                "Curso Regular",
                                "Período Atual",
                                "Integral",
                                emailInformado,
                                SituacaoAluno.values()[0],
                                null,
                                null,
                                null,
                                List.of(),
                                agora
                         );
                    return registros.save(novo);
                });

        if ((registro.getEmail() == null || registro.getEmail().isBlank())
                && emailInformado != null) {
            registro.atualizar(
                    registro.getMatricula(),
                    registro.getCurso(),
                    registro.getPeriodo(),
                    registro.getTurno(),
                    emailInformado,
                    registro.getSituacao(),
                    registro.getIra(),
                    registro.getChTotalPrevista(),
                    registro.getChTotalCumprida(),
                    List.copyOf(registro.getDisciplinas()),
                    agora
            );

            registros.save(registro);
        }

        String observacoesLimpas =
                limparPrefixoEmail(dados.observacoes());

        Solicitacao s = solicitacoes.save(
                factory.criar(
                        usuario.id(),
                        usuario.nome(),
                        usuario.cpf(),
                        registro,
                        dados.tipo(),
                        dados.finalidade(),
                        observacoesLimpas
                )
        );

        s.definirProtocolo(LocalDate.now(clock).getYear());

        apoio.registrarHistorico(
                s,
                null,
                usuario.nome(),
                "Solicitação aberta pelo estudante."
        );

        if (s.getModo() == ModoEmissao.IMEDIATA) {
            StatusSolicitacao antes = s.getStatus();
            String codigo = apoio.gerarCodigoUnico();

            s.emitirAutomaticamente(codigo, agora);

            apoio.registrarHistorico(
                    s,
                    antes,
                    "Sistema",
                    "Documento emitido automaticamente."
            );

            notificacoes.registrar(
                    usuario.id(),
                    s.getTipo().nome()
                            + " (" + s.getProtocolo() + ") emitido. Código: "
                            + CodigoAutenticacao.formatar(codigo) + ".",
                    "Emissão"
            );
        } else {
            notificacoes.registrar(
                    usuario.id(),
                    "Solicitação " + s.getProtocolo()
                            + " (" + s.getTipo().nome() + ") registrada. Prazo: "
                            + s.getPrazo().format(DATA) + ".",
                    "Status"
            );
        }

        return SolicitacaoResposta.de(s, LocalDate.now(clock));
    }

    @Transactional
    public SolicitacaoResposta corrigir(
            UsuarioAutenticado usuario,
            String protocolo,
            CorrigirSolicitacao dados
    ) {
        if (usuario.perfil() != Perfil.ALUNO) {
            throw new AccessDeniedException(
                    "Somente o estudante responsável pode corrigir o pedido."
            );
        }

        Solicitacao s = solicitacoes.findByProtocolo(protocolo)
                .filter(pedido ->
                        pedido.getSolicitanteId().equals(usuario.id())
                )
                .orElseThrow(() ->
                        new NaoEncontradoException("Pedido não encontrado.")
                );

        if (s.getStatus() != StatusSolicitacao.CORRECAO_SOLICITADA) {
            throw new RegraNegocioException(
                    "Só é possível reenviar pedidos com correção solicitada."
            );
        }

        if (dados == null
                || dados.observacoes() == null
                || dados.observacoes().isBlank()) {
            throw new RegraNegocioException(
                    "Descreva a correção realizada."
            );
        }

        if (dados.observacoes().length() > 1000) {
            throw new RegraNegocioException(
                    "A correção pode ter até 1000 caracteres."
            );
        }

        StatusSolicitacao statusAnterior = s.getStatus();

        s.reenviarCorrecao(
                dados.observacoes().trim(),
                OffsetDateTime.now(clock)
        );

        apoio.registrarHistorico(
                s,
                statusAnterior,
                usuario.nome(),
                "Solicitação corrigida e reenviada pelo estudante."
        );

        notificacoes.registrar(
                usuario.id(),
                "A correção do pedido " + s.getProtocolo()
                        + " foi recebida. Aguarde uma nova análise da secretaria.",
                "Status"
        );

        return SolicitacaoResposta.de(s, LocalDate.now(clock));
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResposta> minhas(UUID usuarioId) {
        LocalDate hoje = LocalDate.now(clock);

        return solicitacoes.findBySolicitanteIdOrderByCriadoEmDesc(usuarioId)
                .stream()
                .map(s -> SolicitacaoResposta.de(s, hoje))
                .toList();
    }

    @Transactional(readOnly = true)
    public SolicitacaoDetalhe detalhe(
            UsuarioAutenticado usuario,
            String protocolo
    ) {
        Solicitacao s = visivel(usuario, protocolo);

        List<HistoricoItem> itens = historico
                .findBySolicitacaoIdOrderByEmAsc(s.getId())
                .stream()
                .map(HistoricoItem::de)
                .toList();

        return new SolicitacaoDetalhe(
                SolicitacaoResposta.de(s, LocalDate.now(clock)),
                itens
        );
    }

    @Transactional(readOnly = true)
    public DocumentoResposta documento(
            UsuarioAutenticado usuario,
            String protocolo
    ) {
        Solicitacao s = visivel(usuario, protocolo);

        if (s.getStatus() != StatusSolicitacao.FINALIZADA) {
            throw new RegraNegocioException(
                    "O documento ainda não foi emitido."
            );
        }

        RegistroAcademico registro = registros
                .findById(s.getSolicitanteCpf())
                .orElse(null);

        boolean comHistorico =
                s.getTipo() == TipoDocumento.HISTORICO_SIMPLES_CONFERENCIA
                        || s.getTipo() == TipoDocumento.HISTORICO_FINAL;

        List<DisciplinaResposta> disciplinas =
                (registro == null || !comHistorico)
                        ? List.of()
                        : registro.getDisciplinas()
                                .stream()
                                .map(DisciplinaResposta::de)
                                .toList();

        Titular titular = new Titular(
                s.getSolicitanteNome(),
                formatarCpf(s.getSolicitanteCpf()),
                s.getMatricula(),
                s.getCurso(),
                s.getPeriodo(),
                s.getTurno(),
                s.getEmail(),
                s.getSituacao() == null ? null : s.getSituacao().rotulo(),
                s.getIra()
        );

        String codigo =
                CodigoAutenticacao.formatar(s.getCodigoAutenticacao());

        return new DocumentoResposta(
                s.getProtocolo(),
                s.getTipo().name(),
                s.getTipo().nome(),
                s.getFinalidade().rotulo(),
                s.getObservacoes(),
                codigo,
                montarUrl(s.getCodigoAutenticacao()),
                s.getEmitidoEm(),
                titular,
                registro == null || !comHistorico
                        ? null
                        : registro.getChTotalPrevista(),
                registro == null || !comHistorico
                        ? null
                        : registro.getChTotalCumprida(),
                disciplinas
        );
    }

    /** O dono do pedido e a secretaria enxergam; para os demais é como se não existisse. */
    private Solicitacao visivel(
            UsuarioAutenticado usuario,
            String protocolo
    ) {
        return solicitacoes.findByProtocolo(protocolo)
                .filter(s ->
                        s.getSolicitanteId().equals(usuario.id())
                                || usuario.atendeSecretaria()
                )
                .orElseThrow(() ->
                        new NaoEncontradoException("Pedido não encontrado.")
                );
    }

    private String montarUrl(String codigo) {
        String separador = urlValidacao.contains("?") ? "&" : "?";
        return urlValidacao + separador + "validar=" + codigo;
    }

    private static String extrairEmailInformado(String observacoes) {
        if (observacoes == null || !observacoes.startsWith("[EMAIL:")) {
            return null;
        }

        int fim = observacoes.indexOf(']');

        if (fim <= 7) {
            return null;
        }

        String email = observacoes.substring(7, fim).trim();

        return email.isEmpty() ? null : email;
    }

    private static String limparPrefixoEmail(String observacoes) {
        if (observacoes == null || !observacoes.startsWith("[EMAIL:")) {
            return observacoes;
        }

        int fim = observacoes.indexOf(']');

        if (fim < 0) {
            return observacoes;
        }

        String resto = observacoes.substring(fim + 1).trim();

        return resto.isEmpty() ? null : resto;
    }

    private static String formatarCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) {
            return cpf;
        }

        return cpf.substring(0, 3) + "."
                + cpf.substring(3, 6) + "."
                + cpf.substring(6, 9) + "-"
                + cpf.substring(9);
    }
}