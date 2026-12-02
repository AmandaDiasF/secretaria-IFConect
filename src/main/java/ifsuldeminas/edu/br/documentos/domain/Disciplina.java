package ifsuldeminas.edu.br.documentos.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

/** Linha do histórico escolar (componente curricular cursado). */
@Embeddable
public class Disciplina {
    @Column(nullable = false, length = 30)
    private String periodo;
    @Column(length = 30)
    private String codigo;
    @Column(nullable = false, length = 200)
    private String nome;
    @Column(precision = 6, scale = 1)
    private BigDecimal ch;
    @Column(precision = 4, scale = 1)
    private BigDecimal nota;
    private Integer frequencia;
    @Column(nullable = false, length = 40)
    private String situacao;

    protected Disciplina() {
    }

    public Disciplina(String periodo, String codigo, String nome, BigDecimal ch,
                      BigDecimal nota, Integer frequencia, String situacao) {
        this.periodo = periodo;
        this.codigo = codigo;
        this.nome = nome;
        this.ch = ch;
        this.nota = nota;
        this.frequencia = frequencia;
        this.situacao = situacao;
    }

    public String getPeriodo() { return periodo; }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public BigDecimal getCh() { return ch; }
    public BigDecimal getNota() { return nota; }
    public Integer getFrequencia() { return frequencia; }
    public String getSituacao() { return situacao; }
}
