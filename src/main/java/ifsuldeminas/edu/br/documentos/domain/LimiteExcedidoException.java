package ifsuldeminas.edu.br.documentos.domain;

/** Muitas tentativas em pouco tempo (vira HTTP 429). */
public class LimiteExcedidoException extends RuntimeException {
    public LimiteExcedidoException(String mensagem) { super(mensagem); }
}
