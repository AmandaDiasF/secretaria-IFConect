package ifsuldeminas.edu.br.documentos.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/** Pedido de documento. Guarda uma cópia dos dados do aluno no momento do pedido/emissão. */
@Entity
@Table(name = "solicitacoes")
public class Solicitacao {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "solicitacao_seq")
    @SequenceGenerator(name = "solicitacao_seq", sequenceName = "solicitacao_seq", allocationSize = 1)
    private Long id;
    @Column(length = 20, unique = true)
    private String protocolo;

    @Column(nullable = false)
    private UUID solicitanteId;
    @Column(nullable = false)
    private String solicitanteNome;
    @Column(nullable = false, length = 11)
    private String solicitanteCpf;
    private String matricula;
    private String curso;
    private String periodo;
    private String turno;
    private String email;
    @Enumerated(EnumType.STRING)
    private SituacaoAluno situacao;
    @Column(precision = 4, scale = 2)
    private BigDecimal ira;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDocumento tipo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ModoEmissao modo;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Finalidade finalidade;
    @Column(length = 1000)
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Prioridade prioridade;
    @Column(nullable = false)
    private int prioridadeOrdem;
    private LocalDate prazo;
    private String responsavel;
    @Column(length = 500)
    private String motivoCorrecao;
    @Column(length = 12, unique = true)
    private String codigoAutenticacao;
    private OffsetDateTime emitidoEm;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime criadoEm;
    @Column(nullable = false)
    private OffsetDateTime atualizadoEm;
    @Version
    private Long versao;

    protected Solicitacao() {
    }

    public Solicitacao(UUID solicitanteId, String solicitanteNome, String solicitanteCpf,
                       RegistroAcademico registro, TipoDocumento tipo, Finalidade finalidade,
                       String observacoes, Prioridade prioridade, LocalDate prazo, OffsetDateTime agora) {
        this.solicitanteId = solicitanteId;
        this.solicitanteNome = solicitanteNome;
        this.solicitanteCpf = solicitanteCpf;
        this.tipo = tipo;
        this.modo = tipo.modo();
        this.finalidade = finalidade;
        this.observacoes = observacoes;
        this.prioridade = prioridade;
        this.prioridadeOrdem = prioridade.ordem();
        this.prazo = prazo;
        this.status = StatusSolicitacao.AGUARDANDO_VALIDACAO;
        this.responsavel = "Fila da Secretaria";
        this.criadoEm = agora;
        this.atualizadoEm = agora;
        atualizarDadosAcademicos(registro);
    }

    /** Define o protocolo (DOC-ano-0001) a partir do id gerado. Chamar logo após o primeiro save. */
    public void definirProtocolo(int ano) {
        this.protocolo = String.format("DOC-%d-%04d", ano, id);
    }

    public void atualizarDadosAcademicos(RegistroAcademico r) {
        this.matricula = r.getMatricula();
        this.curso = r.getCurso();
        this.periodo = r.getPeriodo();
        this.turno = r.getTurno();
        this.email = r.getEmail();
        this.situacao = r.getSituacao();
        this.ira = r.getIra();
    }

    // ---------- transições de status (a regra do fluxo fica aqui) ----------

    /** Documentos de emissão imediata: sai pronto, sem fila. */
    public void emitirAutomaticamente(String codigo, OffsetDateTime agora) {
        if (modo != ModoEmissao.IMEDIATA) {
            throw new TransicaoInvalidaException("Este documento precisa de análise da secretaria.");
        }
        finalizar("Emissão Automática (Sistema)", codigo, agora);
    }

    public void iniciarAnalise(String servidor, OffsetDateTime agora) {
        if (status != StatusSolicitacao.AGUARDANDO_VALIDACAO && status != StatusSolicitacao.CORRECAO_SOLICITADA) {
            throw new TransicaoInvalidaException(
                    "Só é possível iniciar a análise de pedidos aguardando validação ou com correção solicitada.");
        }
        this.status = StatusSolicitacao.EM_ANALISE;
        this.responsavel = servidor;
        this.motivoCorrecao = null;
        this.atualizadoEm = agora;
    }

    public void pedirCorrecao(String servidor, String motivo, OffsetDateTime agora) {
        if (status != StatusSolicitacao.AGUARDANDO_VALIDACAO && status != StatusSolicitacao.EM_ANALISE) {
            throw new TransicaoInvalidaException("Este pedido não está em fase de análise.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new RegraNegocioException("Informe o motivo da correção.");
        }
        this.status = StatusSolicitacao.CORRECAO_SOLICITADA;
        this.responsavel = servidor;
        this.motivoCorrecao = motivo.trim();
        this.atualizadoEm = agora;
    }
public void reenviarCorrecao(String observacoes, OffsetDateTime agora) {
    if (status != StatusSolicitacao.CORRECAO_SOLICITADA) {
        throw new TransicaoInvalidaException(
                "Só é possível reenviar pedidos com correção solicitada."
        );
    }

    if (observacoes == null || observacoes.isBlank()) {
        throw new RegraNegocioException(
                "Descreva a correção realizada."
        );
    }

    String texto = observacoes.trim();

    if (texto.length() > 1000) {
        throw new RegraNegocioException(
                "A correção pode ter até 1000 caracteres."
        );
    }

    this.observacoes = texto;
    this.status = StatusSolicitacao.AGUARDANDO_VALIDACAO;
    this.responsavel = "Fila da Secretaria";
    this.motivoCorrecao = null;
    this.atualizadoEm = agora;
}
    public void emitir(String servidor, String codigo, OffsetDateTime agora) {
        if (status != StatusSolicitacao.EM_ANALISE) {
            throw new TransicaoInvalidaException("Inicie a análise antes de emitir o documento.");
        }
        finalizar(servidor, codigo, agora);
    }

    private void finalizar(String responsavel, String codigo, OffsetDateTime agora) {
        this.status = StatusSolicitacao.FINALIZADA;
        this.responsavel = responsavel;
        this.codigoAutenticacao = codigo;
        this.emitidoEm = agora;
        this.motivoCorrecao = null;
        this.atualizadoEm = agora;
    }

    public boolean atrasada(LocalDate hoje) {
        return prazo != null && status != StatusSolicitacao.FINALIZADA && hoje.isAfter(prazo);
    }

    public int getEtapa() { return status.etapa(); }

    public Long getId() { return id; }
    public String getProtocolo() { return protocolo; }
    public UUID getSolicitanteId() { return solicitanteId; }
    public String getSolicitanteNome() { return solicitanteNome; }
    public String getSolicitanteCpf() { return solicitanteCpf; }
    public String getMatricula() { return matricula; }
    public String getCurso() { return curso; }
    public String getPeriodo() { return periodo; }
    public String getTurno() { return turno; }
    public String getEmail() { return email; }
    public SituacaoAluno getSituacao() { return situacao; }
    public BigDecimal getIra() { return ira; }
    public TipoDocumento getTipo() { return tipo; }
    public ModoEmissao getModo() { return modo; }
    public Finalidade getFinalidade() { return finalidade; }
    public String getObservacoes() { return observacoes; }
    public StatusSolicitacao getStatus() { return status; }
    public Prioridade getPrioridade() { return prioridade; }
    public LocalDate getPrazo() { return prazo; }
    public String getResponsavel() { return responsavel; }
    public String getMotivoCorrecao() { return motivoCorrecao; }
    public String getCodigoAutenticacao() { return codigoAutenticacao; }
    public OffsetDateTime getEmitidoEm() { return emitidoEm; }
    public OffsetDateTime getCriadoEm() { return criadoEm; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
}
