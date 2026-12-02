package ifsuldeminas.edu.br.documentos.domain;

public enum Prioridade {
    ALTA("Alta"),
    MEDIA("Média"),
    NORMAL("Normal");

    private final String rotulo;

    Prioridade(String rotulo) { this.rotulo = rotulo; }

    public String rotulo() { return rotulo; }

    /** 0 = mais urgente. Usado para ordenar a fila no banco. */
    public int ordem() { return ordinal(); }
}
