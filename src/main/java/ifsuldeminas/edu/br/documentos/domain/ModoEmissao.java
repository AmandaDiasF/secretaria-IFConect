package ifsuldeminas.edu.br.documentos.domain;

public enum ModoEmissao {
    /** Emitido na hora, sem análise da secretaria. */
    IMEDIATA,
    /** Passa pela fila da secretaria. */
    MANUAL
}
