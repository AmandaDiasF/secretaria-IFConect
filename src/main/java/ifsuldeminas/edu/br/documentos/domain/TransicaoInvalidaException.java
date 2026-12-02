package ifsuldeminas.edu.br.documentos.domain;

/** Mudança de status não permitida no estado atual (vira HTTP 409). */
public class TransicaoInvalidaException extends RegraNegocioException {
    public TransicaoInvalidaException(String mensagem) { super(mensagem); }
}
