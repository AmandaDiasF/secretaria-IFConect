package ifsuldeminas.edu.br.documentos.domain;

public enum SituacaoAluno {
    CURSANDO("Matriculado"),
    TRANCADO("Matrícula trancada"),
    CONCLUIDO("Concluído (egresso)");

    private final String rotulo;

    SituacaoAluno(String rotulo) { this.rotulo = rotulo; }

    public String rotulo() { return rotulo; }
}
