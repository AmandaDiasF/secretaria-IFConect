package ifsuldeminas.edu.br.documentos.domain;

/** Recurso inexistente ou que o usuário não pode ver (vira HTTP 404). */
public class NaoEncontradoException extends RuntimeException {
    public NaoEncontradoException(String mensagem) { super(mensagem); }
}
