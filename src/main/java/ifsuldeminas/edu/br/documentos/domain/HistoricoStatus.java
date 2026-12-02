package ifsuldeminas.edu.br.documentos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

/** Registro imutável de cada mudança de status (quem, quando, de onde para onde). */
@Entity
@Table(name = "historico_status")
public class HistoricoStatus {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private Long solicitacaoId;
    @Enumerated(EnumType.STRING)
    private StatusSolicitacao statusAnterior;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao statusNovo;
    @Column(nullable = false)
    private String autor;
    @Column(length = 500)
    private String observacao;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime em;

    protected HistoricoStatus() {
    }

    public HistoricoStatus(Long solicitacaoId, StatusSolicitacao anterior, StatusSolicitacao novo,
                           String autor, String observacao, OffsetDateTime em) {
        this.solicitacaoId = solicitacaoId;
        this.statusAnterior = anterior;
        this.statusNovo = novo;
        this.autor = autor;
        this.observacao = observacao;
        this.em = em;
    }

    public Long getId() { return id; }
    public Long getSolicitacaoId() { return solicitacaoId; }
    public StatusSolicitacao getStatusAnterior() { return statusAnterior; }
    public StatusSolicitacao getStatusNovo() { return statusNovo; }
    public String getAutor() { return autor; }
    public String getObservacao() { return observacao; }
    public OffsetDateTime getEm() { return em; }
}
