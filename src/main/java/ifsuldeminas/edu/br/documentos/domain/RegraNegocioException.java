package ifsuldeminas.edu.br.documentos.domain;

/** Regra de negócio violada (vira HTTP 422). */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) { super(mensagem); }
}
