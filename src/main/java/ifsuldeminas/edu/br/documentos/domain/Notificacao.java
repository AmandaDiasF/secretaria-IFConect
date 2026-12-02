package ifsuldeminas.edu.br.documentos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

/** Aviso dentro do sistema para o solicitante. */
@Entity
@Table(name = "notificacoes")
public class Notificacao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private UUID usuarioId;
    @Column(nullable = false, length = 300)
    private String titulo;
    @Column(nullable = false, length = 40)
    private String categoria;
    @Column(nullable = false)
    private boolean lida;
    @Column(nullable = false, updatable = false)
    private OffsetDateTime criadaEm;

    protected Notificacao() {
    }

    public Notificacao(UUID usuarioId, String titulo, String categoria, OffsetDateTime criadaEm) {
        this.usuarioId = usuarioId;
        this.titulo = titulo;
        this.categoria = categoria;
        this.criadaEm = criadaEm;
        this.lida = false;
    }

    public Long getId() { return id; }
    public UUID getUsuarioId() { return usuarioId; }
    public String getTitulo() { return titulo; }
    public String getCategoria() { return categoria; }
    public boolean isLida() { return lida; }
    public OffsetDateTime getCriadaEm() { return criadaEm; }
}
