package ifsuldeminas.edu.br.documentos.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Dados acadêmicos oficiais do aluno, cadastrados pela secretaria e ligados ao CPF do login.
 * É a fonte dos documentos: o aluno nunca informa matrícula, curso ou notas.
 */
@Entity
@Table(name = "registros_academicos")
public class RegistroAcademico {
    @Id
    @Column(length = 11)
    private String cpf;
    @Column(nullable = false)
    private String matricula;
    @Column(nullable = false)
    private String curso;
    @Column(nullable = false, length = 60)
    private String periodo;
    @Column(nullable = false, length = 40)
    private String turno;
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoAluno situacao;
    @Column(precision = 4, scale = 2)
    private BigDecimal ira;
    private Integer chTotalPrevista;
    private Integer chTotalCumprida;
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "registro_disciplinas", joinColumns = @JoinColumn(name = "cpf"))
    private List<Disciplina> disciplinas = new ArrayList<>();
    @Column(nullable = false)
    private OffsetDateTime atualizadoEm;

    protected RegistroAcademico() {
    }

    public RegistroAcademico(String cpf) {
        this.cpf = cpf;
    }

    public void atualizar(String matricula, String curso, String periodo, String turno, String email,
                          SituacaoAluno situacao, BigDecimal ira, Integer chTotalPrevista,
                          Integer chTotalCumprida, List<Disciplina> novasDisciplinas, OffsetDateTime agora) {
        this.matricula = matricula;
        this.curso = curso;
        this.periodo = periodo;
        this.turno = turno;
        this.email = email;
        this.situacao = situacao;
        this.ira = ira;
        this.chTotalPrevista = chTotalPrevista;
        this.chTotalCumprida = chTotalCumprida;
        this.disciplinas.clear();
        if (novasDisciplinas != null) {
            this.disciplinas.addAll(novasDisciplinas);
        }
        this.atualizadoEm = agora;
    }

    public String getCpf() { return cpf; }
    public String getMatricula() { return matricula; }
    public String getCurso() { return curso; }
    public String getPeriodo() { return periodo; }
    public String getTurno() { return turno; }
    public String getEmail() { return email; }
    public SituacaoAluno getSituacao() { return situacao; }
    public BigDecimal getIra() { return ira; }
    public Integer getChTotalPrevista() { return chTotalPrevista; }
    public Integer getChTotalCumprida() { return chTotalCumprida; }
    public List<Disciplina> getDisciplinas() { return disciplinas; }
    public OffsetDateTime getAtualizadoEm() { return atualizadoEm; }
}
