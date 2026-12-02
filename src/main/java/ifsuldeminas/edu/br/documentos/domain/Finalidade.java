package ifsuldeminas.edu.br.documentos.domain;

public enum Finalidade {
    USO_PESSOAL("Uso pessoal do estudante ou egresso"),
    EMPRESA_ESTAGIO_TRABALHO("Apresentação em empresa de estágio ou trabalho"),
    OUTRA_INSTITUICAO("Transferência ou ingresso em outra instituição de ensino"),
    ORGAO_PUBLICO_ASSISTENCIA("Órgão público ou programa estudantil");

    private final String rotulo;

    Finalidade(String rotulo) { this.rotulo = rotulo; }

    public String rotulo() { return rotulo; }
}
