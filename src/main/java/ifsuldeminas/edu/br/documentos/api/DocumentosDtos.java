package ifsuldeminas.edu.br.documentos.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import ifsuldeminas.edu.br.documentos.domain.Disciplina;
import ifsuldeminas.edu.br.documentos.domain.Finalidade;
import ifsuldeminas.edu.br.documentos.domain.HistoricoStatus;
import ifsuldeminas.edu.br.documentos.domain.Notificacao;
import ifsuldeminas.edu.br.documentos.domain.RegistroAcademico;
import ifsuldeminas.edu.br.documentos.domain.SituacaoAluno;
import ifsuldeminas.edu.br.documentos.domain.Solicitacao;
import ifsuldeminas.edu.br.documentos.domain.StatusSolicitacao;
import ifsuldeminas.edu.br.documentos.domain.TipoDocumento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Todos os DTOs (records) do módulo, agrupados como no padrão da turma. */
public final class DocumentosDtos {
    private DocumentosDtos() {
    }

    // ---------- tipos ----------
    public record TipoDocumentoResposta(String codigo, String nome, String modo, int prazoDiasUteis) {
        public static TipoDocumentoResposta de(TipoDocumento t) {
            return new TipoDocumentoResposta(t.name(), t.nome(), t.modo().name(), t.prazoDiasUteis());
        }
    }

    // ---------- solicitações ----------
    public record CriarSolicitacao(
            @NotNull(message = "Escolha o tipo de documento.") TipoDocumento tipo,
            @NotNull(message = "Informe a finalidade do documento.") Finalidade finalidade,
            @Size(max = 1000, message = "As observações podem ter até 1000 caracteres.") String observacoes) {
    }

    public record CorrigirSolicitacao(
        @NotBlank(message = "Descreva a correção realizada.")
        @Size(
                max = 1000,
                message = "A correção pode ter até 1000 caracteres."
        )
        String observacoes) {
}

    public record SolicitacaoResposta(
            String protocolo, String tipo, String tipoNome, String modo,
            String finalidade, String finalidadeRotulo,
            String status, String statusRotulo, int etapaAtual,
            String prioridade, String prioridadeRotulo,
            LocalDate prazo, boolean atrasada, String responsavel,
            String solicitanteNome, String solicitanteMatricula,
            String observacoes, String motivoCorrecao,
            boolean documentoDisponivel, OffsetDateTime criadaEm, OffsetDateTime emitidoEm) {

        public static SolicitacaoResposta de(Solicitacao s, LocalDate hoje) {
            return new SolicitacaoResposta(
                    s.getProtocolo(), s.getTipo().name(), s.getTipo().nome(), s.getModo().name(),
                    s.getFinalidade().name(), s.getFinalidade().rotulo(),
                    s.getStatus().name(), s.getStatus().rotulo(), s.getEtapa(),
                    s.getPrioridade().name(), s.getPrioridade().rotulo(),
                    s.getPrazo(), s.atrasada(hoje), s.getResponsavel(),
                    s.getSolicitanteNome(), s.getMatricula(),
                    s.getObservacoes(), s.getMotivoCorrecao(),
                    s.getStatus() == StatusSolicitacao.FINALIZADA, s.getCriadoEm(), s.getEmitidoEm());
        }
    }

    public record HistoricoItem(String de, String para, String autor, String observacao, OffsetDateTime em) {
        public static HistoricoItem de(HistoricoStatus h) {
            return new HistoricoItem(
                    h.getStatusAnterior() == null ? null : h.getStatusAnterior().rotulo(),
                    h.getStatusNovo().rotulo(), h.getAutor(), h.getObservacao(), h.getEm());
        }
    }

    public record SolicitacaoDetalhe(SolicitacaoResposta solicitacao, List<HistoricoItem> historico) {
    }

    // ---------- documento emitido ----------
    public record DisciplinaResposta(String periodo, String codigo, String nome, BigDecimal ch,
                                     BigDecimal nota, Integer frequencia, String situacao) {
        public static DisciplinaResposta de(Disciplina d) {
            return new DisciplinaResposta(d.getPeriodo(), d.getCodigo(), d.getNome(), d.getCh(),
                    d.getNota(), d.getFrequencia(), d.getSituacao());
        }
    }

    public record Titular(String nome, String cpf, String matricula, String curso, String periodo,
                          String turno, String email, String situacao, BigDecimal ira) {
    }

    /** Conteúdo do documento. O front monta o modelo oficial (e o QR Code) a partir disto. */
    public record DocumentoResposta(
            String protocolo, String tipo, String tipoNome, String finalidadeRotulo, String observacoes,
            String codigoAutenticacao, String urlValidacao, OffsetDateTime emitidoEm,
            Titular titular, Integer chTotalPrevista, Integer chTotalCumprida,
            List<DisciplinaResposta> disciplinas) {
    }

    // ---------- validação pública ----------
    public record ValidacaoResposta(boolean valido, String tipoNome, String titular, String matricula,
                                    LocalDate emitidoEm, String protocolo) {
        public static ValidacaoResposta invalido() {
            return new ValidacaoResposta(false, null, null, null, null, null);
        }
    }

    // ---------- notificações ----------
    public record NotificacaoResposta(Long id, String titulo, String categoria, boolean lida, OffsetDateTime criadaEm) {
        public static NotificacaoResposta de(Notificacao n) {
            return new NotificacaoResposta(n.getId(), n.getTitulo(), n.getCategoria(), n.isLida(), n.getCriadaEm());
        }
    }

    // ---------- atendimento (secretaria) ----------
    public record PedirCorrecao(
            @NotBlank(message = "Informe o motivo da correção.")
            @Size(max = 500, message = "O motivo pode ter até 500 caracteres.") String motivo) {
    }

    public record TotalPorTipo(String tipo, String nome, long total) {
    }

    public record Indicadores(long naFila, long prioridadeAlta, long emissoesAutomaticas, long atrasadas,
                              Double tempoMedioAnaliseHoras, List<TotalPorTipo> porTipo) {
    }

    public record PaginaResposta<T>(List<T> conteudo, int pagina, int tamanho, long totalElementos, int totalPaginas) {
    }

    // ---------- registro acadêmico (dados oficiais do aluno) ----------
    public record DisciplinaEntrada(
            @NotBlank(message = "Informe o período da disciplina.") String periodo,
            String codigo,
            @NotBlank(message = "Informe o nome da disciplina.") String nome,
            @NotNull(message = "Informe a carga horária.") @DecimalMin("0") BigDecimal ch,
            @DecimalMin("0") @DecimalMax("10") BigDecimal nota,
            @Min(0) @Max(100) Integer frequencia,
            @NotBlank(message = "Informe a situação da disciplina.") String situacao) {
    }

    public record RegistroAcademicoEntrada(
            @NotBlank(message = "Informe a matrícula.") String matricula,
            @NotBlank(message = "Informe o curso.") String curso,
            @NotBlank(message = "Informe o período.") String periodo,
            @NotBlank(message = "Informe o turno.") String turno,
            @Email(message = "E-mail inválido.") String email,
            @NotNull(message = "Informe a situação do aluno.") SituacaoAluno situacao,
            @DecimalMin("0") @DecimalMax("10") BigDecimal ira,
            Integer chTotalPrevista, Integer chTotalCumprida,
            @Valid List<DisciplinaEntrada> disciplinas) {
    }

    public record RegistroAcademicoResposta(
            String cpf, String matricula, String curso, String periodo, String turno, String email,
            String situacao, BigDecimal ira, Integer chTotalPrevista, Integer chTotalCumprida,
            List<DisciplinaResposta> disciplinas, OffsetDateTime atualizadoEm) {
        public static RegistroAcademicoResposta de(RegistroAcademico r) {
            return new RegistroAcademicoResposta(
                    r.getCpf(), r.getMatricula(), r.getCurso(), r.getPeriodo(), r.getTurno(), r.getEmail(),
                    r.getSituacao().name(), r.getIra(), r.getChTotalPrevista(), r.getChTotalCumprida(),
                    r.getDisciplinas().stream().map(DisciplinaResposta::de).toList(), r.getAtualizadoEm());
        }
    }

    // ---------- quem sou eu ----------
     public record Eu(
            String id,
            String nome,
            String cpf,
            String perfil,
            String matricula
    ) {
    }
}
