package ifsuldeminas.edu.br.documentos.domain;

import static ifsuldeminas.edu.br.documentos.domain.ModoEmissao.IMEDIATA;
import static ifsuldeminas.edu.br.documentos.domain.ModoEmissao.MANUAL;

public enum TipoDocumento {
    DECLARACAO_MATRICULA("Declaração de Matrícula", IMEDIATA, 0),
    DECLARACAO_DURACAO_INTEGRALIZACAO("Declaração de Duração e Integralização do Curso", IMEDIATA, 0),
    ATESTADO_FREQUENCIA("Atestado de Frequência", IMEDIATA, 0),
    COMPROVANTE_MATRICULA("Comprovante de Matrícula", IMEDIATA, 0),
    COMPROVANTE_SITUACAO_ALUNO("Comprovante de Situação do Aluno", IMEDIATA, 0),
    HISTORICO_SIMPLES_CONFERENCIA("Histórico Escolar para Simples Conferência", IMEDIATA, 0),
    DECLARACAO_ESTAGIO("Declaração para Estágio", MANUAL, 2),
    HISTORICO_FINAL("Histórico Escolar Final", MANUAL, 5),
    EMENTA_DISCIPLINAS("Ementa de Disciplinas", MANUAL, 4),
    CERTIFICADO_DIPLOMA_DIGITAL("Certificado / Diploma Digital", MANUAL, 10);

    private final String nome;
    private final ModoEmissao modo;
    private final int prazoDiasUteis;

    TipoDocumento(String nome, ModoEmissao modo, int prazoDiasUteis) {
        this.nome = nome;
        this.modo = modo;
        this.prazoDiasUteis = prazoDiasUteis;
    }

    public String nome() { return nome; }
    public ModoEmissao modo() { return modo; }
    public int prazoDiasUteis() { return prazoDiasUteis; }
}
